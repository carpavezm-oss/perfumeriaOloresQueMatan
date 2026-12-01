integrantes: daniel delgado y carolina pavez


Olores Que Matan es un proyecto Full Stack de una tienda online de perfumes, desarrollado con React, Spring Boot, MySQL y Docker.

Las tecnologías utilizadas en el proyecto son Java 21, Spring Boot, React, MySQL, Spring Security, JWT, Swagger, Docker y Docker Compose.

Para ejecutar el proyecto es necesario tener Docker Desktop instalado y funcionando.

Una vez descargado y descomprimido el proyecto, se debe abrir la carpeta principal en Visual Studio Code y ejecutar el siguiente comando en la terminal:

docker compose up -d --build

Para comprobar que todos los contenedores estén funcionando, ejecutar:

docker compose ps


La aplicación web Olores Que Matan se encuentra disponible en la siguiente dirección:

http://localhost:5173

La documentación de las APIs mediante Swagger se encuentra disponible en las siguientes direcciones:

Usuarios y productos:
http://localhost:8081/swagger-ui/index.html

Imágenes:
http://localhost:8082/swagger-ui/index.html

Frontend:
http://localhost:8083/swagger-ui/index.html

Backend:
http://localhost:8084/swagger-ui/index.html

MySQL se ejecuta dentro de Docker utilizando el puerto 3307 de localhost.

Las bases de datos utilizadas son:

db_usuarios_productos
db_imagenes
db_frontend
db_backend

Para detener todos los contenedores del proyecto, ejecutar:

docker compose down

Para volver a iniciar el proyecto, ejecutar:

docker compose up -d

Para actualizar el proyecto después de realizar modificaciones en el código, ejecutar:

docker compose up -d --build


El sistema cuenta con tres roles de usuario. El administrador tiene acceso completo al sistema, el vendedor puede visualizar los productos y las órdenes, y el cliente puede acceder a la tienda y realizar compras.
