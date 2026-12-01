# Olores que Matan — Backend y ventas

Java 21, Spring Boot 4.1.3, MySQL, Swagger, HATEOAS y JWT. Puerto 8084. Usa `db_backend` y el mismo JWT_SECRET de usuarios-productos. Sin Docker.

## Arranque (PowerShell)

```powershell
$env:DB_PASSWORD = Read-Host "Contraseña de MySQL"
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable("JWT_SECRET", "User")
.\mvnw.cmd clean spring-boot:run
```

Swagger: http://localhost:8084/swagger-ui/index.html

## Integración obligatoria para comprar

El primer microservicio todavía no tiene una operación atómica de descuento de stock. No usamos PATCH público ni concedemos privilegios de administrador al cliente. Copiar los tres archivos de `integracion-usuarios-productos` al proyecto **usuarios-productos**, en sus paquetes correspondientes: `models/StockReservaModel.java`, `services/StockReservaService.java`, `controllers/StockReservaController.java`.

En su `config/SecurityConfig.java`, dentro de `authorizeHttpRequests`, antes de `.anyRequest()` y de reglas generales que puedan coincidir, agregar:

```java
.requestMatchers(HttpMethod.POST, "/api/v1/interno/stock/reservas")
.hasRole("VENTAS_INTERNO")
```

No crear ese rol en MySQL ni asignarlo a usuarios: el servicio de ventas genera un token interno de 60 segundos firmado con la clave compartida. Reiniciar usuarios-productos. Hibernate creará `stock_reserva` y `stock_reserva_detalle`. Para evitar carreras con ediciones administrativas de stock, las escrituras administrativas de ProductoService también deben bloquear la fila antes de leerla y modificarla; revisar su código real antes de entrega. La integración presupone los nombres y tipos de los modelos vistos en la conversación.

## Prueba de compra

1. Crear un producto activo con stock y precio positivo en 8081. Iniciar sesión allí con un usuario activo.
2. Copiar su JWT en Authorize de Swagger 8084.
3. POST `/api/v1/boletas`:

```json
{"referencia":"a1730e9a-8900-4a27-95eb-fcc75fa6ae64","productos":[{"productoId":1,"cantidad":2}]}
```

Reemplazar 1 por un ID existente. Generar una referencia UUID nueva para cada compra distinta; mantenerla idéntica al reintentar la misma compra. En React usar `crypto.randomUUID()`.

El precio y el usuario se verifican en el servidor de productos, no se aceptan precios del navegador. La boleta se guarda inicialmente PENDIENTE; la reserva de stock se realiza en una transacción independiente y es idempotente. Si se confirma, la boleta pasa a CONFIRMADA. Si falla la comunicación, queda PENDIENTE; repetir exactamente el POST con la misma referencia permite recuperar la reserva sin descontar dos veces. No existe una transacción global entre las dos bases; no hay cancelación automática ni tarea de reconciliación. Las compras confirmadas son registros inmutables. No se incluye pago real ni emisión tributaria SII.

GET `/api/v1/boletas`: clientes ven sus compras, administrador ve todas. GET `/api/v1/boletas/{id}` aplica el mismo control. Los detalles se incluyen en la boleta. No hay PUT/PATCH/DELETE de boletas para preservar el historial. Los tokens vigentes pueden conservar permisos hasta su expiración; no hay revocación inmediata. Se utiliza correo como identidad del JWT, por lo que cambiarlo requiere una estrategia de migración del historial antes de producción.

## Verificación

` .\mvnw.cmd test ` requiere MySQL y las variables para la prueba de contexto original. Pruebas unitarias de cálculo y DTO no requieren MySQL. No subir contraseñas, JWT_SECRET, tokens, logs ni target a GitHub.
