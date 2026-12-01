# Olores que Matan - Frontend API
Microservicio de contenido, no sustituye React. Puerto 8083, MySQL db_frontend, Java 21, Spring Boot 4.1.3. Conserva campos de blog del React existente. Banners y secciones son extensiones propuestas.

## Arranque (PowerShell)
```powershell
$env:DB_PASSWORD = Read-Host "Contraseña de MySQL"
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable("JWT_SECRET", "User")
.\mvnw.cmd clean spring-boot:run
```
Usar la misma clave JWT de usuarios-productos. Crear db_frontend si no existe. Hibernate crea tablas. Swagger: http://localhost:8083/swagger-ui/index.html

## API
Base `/api/v1/contenido`. Recursos `blogs`, `banners`, `secciones`. GET colección y GET por ID públicos (solo activos). GET `/admin` y `/admin/{id}`, POST, PUT, PATCH y DELETE requieren JWT con ROLE_ADMINISTRADOR. Eliminar es físico; PATCH activo=false oculta sin eliminar. JWT se obtiene en 8081. Swagger Authorize: pegar solo token. CORS origen configurable FRONTEND_ORIGIN, por defecto http://localhost:5173. Los enlaces de imagen son referencias, no se guardan binarios aquí.

POST blogs ejemplo:
```json
{"titulo":"Consejos de perfumería","resumen":"Cómo elegir una fragancia","contenido":"Prueba la fragancia en tu piel.","autor":"Equipo Olores Que Matan","fecha":"2026-11-28","activo":true}
```
POST banners: `{"titulo":"Olores Que Matan","descripcion":"Descubre nuestra colección","enlace":"/productos","orden":0,"activo":true}`
POST secciones: `{"clave":"inicio","titulo":"Bienvenido","contenido":"Descubre nuestra colección","orden":0,"activo":true}`

No incluye modificación de React, datos iniciales automáticos ni conexión directa a otras bases. Probar con `mvnw.cmd test`. No publicar contraseñas, JWT ni target.
