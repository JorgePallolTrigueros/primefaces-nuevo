/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.pallol.novela.service;

import entities.Rol;
import entities.Usuario;
import com.pallol.novela.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;


@Service
public class UsuarioPersonaService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String codigo) {
        Usuario usuario = usuarioRepository.findByCodigo(codigo);
        if (usuario == null || usuario.getContrasena() == null
                || !usuario.getContrasena().matches("[$]2[aby][$][0-9]{2}[$][./A-Za-z0-9]{53}")) {
            throw new UsernameNotFoundException("Cuenta no disponible");
        }

        Set<GrantedAuthority> grantedAuthorities = new HashSet<>();
        Rol rol = usuario.getRolIdFk();
        if (rol != null) {
            grantedAuthorities.add(new SimpleGrantedAuthority(rol.getNombre()));
        }

        return new org.springframework.security.core.userdetails.User(usuario.getCodigo(), usuario.getContrasena(), grantedAuthorities);
    }
}
