# *Panel administrativo - avance 3 del proyecto final de aplicaciones web*

# Requisitos previos para la instalación
1. Java 21 o superior.
2. Se recomienda instalar el IDE de Intellij Idea, ya que en este fue desarrollado este avance
3. Servicio de mysql y mysql workbench instalado para tener y gestionar la base de datos

# Pasos de configuración
Incluir lo siguiente en application.properties:
spring.application.name=ProyectoFinalAplicacionesWeb

spring.datasource.url=jdbc:mysql://localhost:3306/gamerhubDB?serverTimezone=UTC&createDatabaseIfNotExist=true
spring.datasource.username= (poner tu usuario)
spring.datasource.password= (poner tu contraseña)

spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update

# Instrucciones para ejecutar
1. Instalar el proyecto y abrirlo
2. Asegurarse de haber incluido le mencionado anteriormente en application.properties y verificar que el servicio de mysql esta activo
3. Correr la clase main "ProyectoFinalAplicacionesWebApplication"
4. Entrar a localhost:8080

# Credenciales de prueba
Una vez el proyecto se este corriendo, entra a localhost:8080/registro e introduce los datos necesarios para crear una cuenta de usuario

Ahora inserta los siguientes comandos en orden en mysql workbench para tener una cuenta de admin

use gamerhubDB;

insert into administrador (id) values (1);

con esto ya se puede hacer login como admin

# Tecnologias utilizadas
Thymeleaf, springboot, spring web, jdbc, mysql

# Estructura general del proyecto
*parte de java*

config: clases para configurar que rutas son publicas y cuales ocupan sesion, y encriptado de contraseñas

controller: clases controlador que atienden peticiones http

dto: objetos de transferencia de datos

model: las clases, o tablas de base de datos. Se convierten en dto para moverse entre capas y mostrar

repository: interfaces para acceso a BD que extienden de JpaRepository

service: servicios, clases con logica de negocio que llaman a repository y son llamadas por los controller

*carpeta resources*

/static/imgs: imagenes que usa el proyecto

/static/styles: contiene la hoja de estilos css

/templates: plantillas html
