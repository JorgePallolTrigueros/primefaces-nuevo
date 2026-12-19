package com.pallol.novela;

import entities.Persona;
import entities.Rol;
import entities.Usuario;
import com.pallol.novela.repository.PersonaRepository;
import com.pallol.novela.repository.RolRepository;
import com.pallol.novela.repository.UsuarioRepository;
import com.pallol.novela.service.UsuarioPersonaService;
import com.pallol.novela.service.UsuarioService;
import java.sql.Connection;
import java.util.Date;
import java.util.UUID;
import com.pallol.novela.controller.UsuarioControler;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.server.ResponseStatusException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@BaseTemporal
@Transactional
class UsuarioTest {
    @Autowired DataSource datos;
    @Autowired UsuarioRepository usuarios;
    @Autowired RolRepository roles;
    @Autowired PersonaRepository personas;
    @Autowired UsuarioService cuentas;
    @Autowired UsuarioPersonaService detalles;
    @Autowired PasswordEncoder encoder;
    @Autowired AuthenticationManager acceso;

    @Test
    void elFormularioNoPermiteCambiarIdentificadorNiRol(@Autowired UsuarioControler formulario) {
        Usuario usuario = new Usuario();
        WebDataBinder binder = new WebDataBinder(usuario, "usuario");
        formulario.camposUsuario(binder);
        binder.bind(new MutablePropertyValues().add("codigo", "lectora").add("usuarioId", 1).add("rolIdFk.rolId", 1));
        assertEquals("lectora", usuario.getCodigo());
        assertNull(usuario.getUsuarioId());
        assertNull(usuario.getRolIdFk());
    }

    @Test
    void evitaElTruncadoDeClavesLargasEnBcrypt() {
        String limite = UUID.randomUUID().toString() + UUID.randomUUID().toString();
        String hash = encoder.encode(limite);
        assertFalse(encoder.matches(limite + "x", hash));
        Usuario usuario = new Usuario();
        usuario.setContrasena(limite.substring(1) + "ñ");
        assertThrows(ResponseStatusException.class, () -> cuentas.creaOActualizaUsuario(usuario));
    }

    @Test
    void usuarioTest() throws Exception {
        try (Connection conexion = datos.getConnection()) {
            assertTrue(conexion.getMetaData().getURL().startsWith("jdbc:h2:mem:"));
        }

        Rol rol = new Rol();
        rol.setRolId(2);
        rol.setNombre("ROLE_USER");
        String clave = UUID.randomUUID().toString();
        Usuario usuario = new Usuario();
        usuario.setCodigo("lectora");
        usuario.setEstado(true);
        usuario.setRolIdFk(roles.save(rol));
        usuario.setContrasena(clave);
        usuario = cuentas.creaOActualizaUsuario(usuario);

        Persona persona = new Persona();
        persona.setNombre("Luz");
        persona.setFechaNacimiento(new Date(0L));
        persona.setUsuarioIdFk(usuario);
        personas.saveAndFlush(persona);
        assertEquals(1, usuarios.obtieneUsuariosConDetalle().size());
        assertTrue(usuario.getContrasena().startsWith("$2"));
        assertTrue(encoder.matches(clave, usuario.getContrasena()));
        assertTrue(acceso.authenticate(new UsernamePasswordAuthenticationToken("lectora", clave)).isAuthenticated());
        assertThrows(BadCredentialsException.class, () -> acceso.authenticate(
                new UsernamePasswordAuthenticationToken("lectora", UUID.randomUUID().toString())));

        // Una cuenta antigua sin un hash válido debe quedar bloqueada hasta restablecer la clave.
        usuario.setContrasena(UUID.randomUUID().toString());
        assertThrows(UsernameNotFoundException.class, () -> detalles.loadUserByUsername("lectora"));
    }
}
