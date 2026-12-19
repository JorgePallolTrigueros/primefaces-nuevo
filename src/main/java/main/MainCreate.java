package main;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import entities.Novela;
import java.util.HashMap;
import java.util.Map;

/**
 * Ejemplo crear objetos en operación OneToOne
 * @author Alan
 */
public class MainCreate {

	public static void main(String[] args) {

		if (args.length != 1 || !"--insertar-ejemplo".equals(args[0])) {
		    throw new IllegalArgumentException("La inserción de ejemplo requiere --insertar-ejemplo");
		}
		Map<String, String> opciones = new HashMap<>();
		opciones.put("javax.persistence.jdbc.url", entorno("NOVELA_EJEMPLO_DB_URL"));
		opciones.put("javax.persistence.jdbc.user", entorno("NOVELA_EJEMPLO_DB_USER"));
		opciones.put("javax.persistence.jdbc.password", entorno("NOVELA_EJEMPLO_DB_PASSWORD"));
		opciones.put("javax.persistence.schema-generation.database.action", "none");
		EntityManagerFactory managerFactory = Persistence.createEntityManagerFactory("crearspring", opciones);
		EntityManager manager = managerFactory.createEntityManager();

		// Creamos nuevos objetos
		Novela novela = new Novela();
		novela.setAnotacion("anotado");
		novela.setCategoriaIdFk(null);
		novela.setDescripciong("Buena");
		novela.setDescripcionp("Buena");
		novela.setImagen("www");
		novela.setNombre("nom");
		novela.setNotas("dd");
		novela.setPrecio(44);
		novela.setVotos(33);

		// Guardar nuevos usuarios (método persist())
		try{
			// Se inicia una transacción
			manager.getTransaction().begin();
			// Se persisten los objetos
			manager.persist(novela);
			// Se realiza commit para hacer efectivas las inserciones
			manager.getTransaction().commit();
		}catch(Exception ex){
			if (manager.getTransaction().isActive()) manager.getTransaction().rollback();
			throw new IllegalStateException("No se pudo insertar la novela de ejemplo.");
		}finally{
			manager.close();
			managerFactory.close();
		}
	}

	private static String entorno(String nombre) {
		String valor = System.getenv(nombre);
		if (valor == null || valor.trim().isEmpty()) throw new IllegalStateException("Falta " + nombre);
		return valor;
	}
}
