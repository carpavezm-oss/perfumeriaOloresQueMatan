# Olores que Matan — microservicio de imágenes

Java 21, Spring Boot 4.1.3, Maven Wrapper, MySQL, puerto 8082. Conserva las versiones del proyecto original y la versión de Springdoc usada en usuarios-productos.

## Ejecutar en Windows

1. Mantener MySQL activo y crear `CREATE DATABASE IF NOT EXISTS db_imagenes;` si aún no existe.
2. Ejecutar usuarios-productos en el puerto 8081. Debe existir un producto antes de subir una imagen.
3. Abrir otra terminal PowerShell dentro de esta carpeta:

```powershell
$env:DB_PASSWORD = Read-Host "Contraseña de MySQL"
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable("JWT_SECRET", "User")
.\mvnw.cmd clean spring-boot:run
```

Usar la misma clave JWT de usuarios-productos; no generar otra. No guardar secretos en GitHub. La conexión usa root local, cambiar para despliegue real. La clave JWT compartida permite verificar y firmar tokens: mantenerla protegida en ambos servidores.

Swagger: http://localhost:8082/swagger-ui/index.html

## Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| GET | /api/v1/imagenes | Público |
| GET | /api/v1/imagenes/{id} | Público |
| GET | /api/v1/imagenes/producto/{productoId} | Público |
| GET | /api/v1/imagenes/{id}/contenido | Público (binario) |
| POST | /api/v1/imagenes | Administrador |
| PUT | /api/v1/imagenes/{id} | Administrador |
| PATCH | /api/v1/imagenes/{id} | Administrador |
| DELETE | /api/v1/imagenes/{id} | Administrador |

POST y PUT: multipart/form-data, parámetro `productoId`, parte `archivo`. POST devuelve 201, PUT/PATCH 200, DELETE 204. PATCH JSON: `{"nombre":"perfume.png"}` o `{"productoId":1}`. El ID es un ejemplo; usar un producto real. Las imágenes se almacenan en LONGBLOB, hasta 5 MiB, PNG/JPEG/WebP (se verifica firma básica, no decodificación completa). Los listados devuelven metadatos y enlaces HATEOAS, no base64. DELETE es físico.

## Prueba desde Swagger

1. Iniciar sesión en http://localhost:8081/swagger-ui/index.html con un administrador real.
2. Copiar el token sin Bearer y pegarlo en Authorize del Swagger de imágenes.
3. POST: ingresar un ID existente y seleccionar una fotografía. Execute. Esperar 201.
4. Abrir GET /api/v1/imagenes/{id}/contenido con el ID devuelto. Debe mostrar la fotografía en el navegador.
5. Probar POST sin token (401), con token de cliente (403), producto inexistente (404), archivo incorrecto (400).

## React

Consultar GET /api/v1/imagenes/producto/{productoId}. Usar el enlace `_links.contenido.href` de cada elemento o construir `http://localhost:8082/api/v1/imagenes/{id}/contenido` en el atributo src de img. Para subir usar FormData con `archivo`, el ID en query string y cabecera Authorization Bearer. No establecer manualmente Content-Type al usar FormData. CORS permite http://localhost:5173, configurable mediante FRONTEND_ORIGIN.

## Integración y límites

La relación entre servicios se valida por HTTP GET al servicio de productos (PRODUCTOS_URL, predeterminado http://localhost:8081). No hay clave foránea entre bases de datos. El servicio de productos debe mantener ese GET público o adaptar la comunicación. La validación comprueba existencia, no estado activo; el catálogo de React debe usar productos activos. Si se elimina un producto no se borran automáticamente las imágenes. No se implementa sincronización distribuida ni revocación inmediata de JWT. Las imágenes son públicas, no usar para documentos privados. Para producción se requiere HTTPS, límites operativos, gestión de secretos y revisión de permisos. Los tests unitarios incluidos no requieren MySQL; ejecutar `.\mvnw.cmd test`. No se pudo compilar ni ejecutar los tests en el entorno de generación porque la descarga de Maven falló. Verificar localmente.
