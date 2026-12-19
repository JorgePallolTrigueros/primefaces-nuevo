# Portal de novelas · Variante JAR

Proyecto histórico de febrero de 2021 para explorar novelas, capítulos, personajes, imágenes y productos. Incluye formularios de alta de usuarios y pantallas de administración con Spring MVC y Thymeleaf. El nombre del repositorio alude a PrimeFaces, aunque el código conservado carece de componentes JSF y vistas XHTML.

**Uso educativo local.** La revisión mantiene Java 8 como nivel de compilación y Spring Boot 2.4.2 para estudiar la estructura de la época. No despliegues esta versión en Internet ni la conectes a datos reales.

## Qué distingue esta variante

Comparte las vistas y casi toda la lógica con [Spring-antiguo](https://github.com/JorgePallolTrigueros/Spring-antiguo), que empaqueta un WAR y conserva más pruebas. Aquí las entidades están en el paquete independiente `entities`, detectado mediante `@EntityScan`. El POM utiliza los módulos de Spring Boot para JPA, seguridad y Thymeleaf, y selecciona `NovelaApplication` como entrada del JAR.

El ejemplo independiente `main.MainCreate` inserta una novela. Su descriptor se conserva en `src/main/java/META-INF/persistence.xml` para el ejercicio y queda fuera de los recursos normales de Maven. Para estudiarlo en el IDE incluye `src/main/java` en la ruta de recursos de ese lanzador. Solo permite una inserción con el argumento explícito `--insertar-ejemplo` y las variables separadas `NOVELA_EJEMPLO_DB_URL`, `NOVELA_EJEMPLO_DB_USER` y `NOVELA_EJEMPLO_DB_PASSWORD`. Reserva una base de pruebas desechable para este ejemplo.

## Compilar y comprobar

Se ha usado Maven 3.9.16 instalado por separado con JDK 21. Configura `JAVA_HOME` y ejecuta desde la raíz del proyecto

```sh
mvn clean verify
```

La primera compilación descarga dependencias de Maven Central. La anotación de pruebas `@BaseTemporal` fuerza una base H2 independiente en memoria con datos sintéticos. Las pruebas verifican el almacenamiento con BCrypt, el inicio de sesión, el rechazo de cuentas antiguas sin hash, el límite de bytes y los campos admitidos en el alta.

El resultado se encuentra en `target/crearspring-0.0.1-SNAPSHOT.jar`. Usa Maven instalado localmente, porque esta variante conserva los scripts del wrapper sin el directorio de arranque completo.

## Configuración de la aplicación

El proyecto presupone un esquema MySQL existente y carece de una migración completa. Para una revisión manual prepara un esquema aislado con datos ficticios. El arranque normal no genera tablas ni ejecuta scripts de inicialización. La dirección de escucha predeterminada es `127.0.0.1`.

| Variable del proceso | Contenido |
| --- | --- |
| `NOVELA_DB_URL` | URL JDBC para la base aislada, sin el usuario ni la contraseña |
| `NOVELA_DB_USER` | Cuenta de pruebas con permisos mínimos, sin administración del esquema |
| `NOVELA_DB_PASSWORD` | Secreto de esa cuenta, suministrado fuera del repositorio |

## Migración de cuentas y límites

Antes de permitir altas, amplía la columna `contrasena` de la tabla de usuarios a `VARCHAR(255)` en el esquema de pruebas. El alta codifica la clave con BCrypt, coste 12, y admite al menos ocho caracteres y hasta 72 bytes UTF-8. El acceso espera un hash BCrypt válido, sin prefijo adicional. Las filas antiguas con contraseñas en claro quedan bloqueadas y requieren restablecimiento por un canal seguro.

Las revisiones anteriores incluían credenciales de conexión. Rótalas si siguen activas y revisa el historial antes de redistribuir el código. Los cambios locales no eliminan datos de commits anteriores.

Antes de considerar un despliegue habría que migrar Spring Boot y sus dependencias a versiones mantenidas, revisar las autorizaciones de cada operación y sustituir la asignación fija del rol 2 por una política explícita. Sigue pendiente validar el esquema real de MySQL y el recorrido completo de los formularios en el navegador.
