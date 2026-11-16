# NurseLogic

Aplicación Java web empaquetada como WAR con Maven, Tomcat y MySQL.

## Configuración local

1. Cree la base de datos `nurselogic` con el esquema del proyecto. Los scripts SQL
   locales se excluyen del repositorio y del WAR porque pueden contener datos
   sensibles. Obtenga el esquema de una fuente autorizada antes del despliegue.
2. Configure MySQL en `src/main/resources/META-INF/persistence.xml`. Por defecto
   se conecta a `localhost:3306` con el usuario `root` y valida el esquema existente.
3. Defina `NURSELOGIC_DB_PASSWORD` en el entorno del proceso de Tomcat antes de
   iniciarlo. `.env.example` documenta el nombre; la aplicación no carga archivos
   `.env` automáticamente. No incluya la contraseña en el repositorio.
4. Compile con `mvnw.cmd test package` en Windows o `./mvnw test package` en
   sistemas Unix, y despliegue el WAR de `target` en Tomcat compatible con Jakarta.

El archivo de configuración anterior se conserva localmente en `.local/` y no se
usa automáticamente. No lo comparta: puede contener credenciales.
