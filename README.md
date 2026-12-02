Olores Que Matan es una aplicación web de venta de perfumes que permite visualizar productos, categorías, ofertas y blogs, registrar usuarios, iniciar sesión, agregar productos al carrito y realizar compras. También cuenta con un panel administrativo para gestionar la información del sistema y diferentes permisos según el rol del usuario.

El proyecto fue desarrollado utilizando Java 21, Spring Boot, React, Vite, HTML, CSS, JavaScript, MySQL, Spring Data JPA, Hibernate, Spring Security, JWT, Swagger, Docker y Docker Compose.

El sistema está dividido en cuatro microservicios: usuarios-productos, imágenes, frontend y backend, además de una interfaz web desarrollada en React. Cada microservicio cuenta con su propia base de datos y se comunica mediante API REST.

Para acceder al proyecto desde internet no es necesario descargar ni instalar ningún programa. La aplicación se encuentra desplegada utilizando Vercel para React, Render para los cuatro microservicios y TiDB Cloud para las bases de datos compatibles con MySQL.

Enlaces del proyecto desplegado:

Olores Que Matan:
https://olores-que-matan.vercel.app

Swagger usuarios-productos:
https://oqm-usuarios-productos.onrender.com/swagger-ui/index.html

Swagger imágenes:
https://oqm-imagenes.onrender.com/swagger-ui/index.html

Swagger frontend:
https://oqm-frontend.onrender.com/swagger-ui/index.html

Swagger backend:
https://oqm-backend.onrender.com/swagger-ui/index.html

Debido a que se utilizan los servicios gratuitos de Render, los microservicios pueden suspenderse por inactividad y tardar en iniciar nuevamente. Se recomienda abrir los cuatro Swagger antes de utilizar la aplicación.

