# ms-notificaciones

Java 17, Spring Boot 3.5.8, Oracle, JWT y Swagger. Puerto 8085.

1. Ejecutar el script de notificaciones del informe en Oracle (`C##ms_notificaciones`, tabla `notificaciones`).
2. Abrir la carpeta con `pom.xml`, ejecutar `MsNotificacionesApplication.java` o `mvn spring-boot:run`.
3. Swagger: http://localhost:8085/swagger-ui.html
4. Usar el access token emitido por identidad para las rutas de usuario y administración.

La configuración local está excluida de Git. No publicar contraseñas ni claves. `usuario_id` es un ID lógico, sin FK a identidad. Usar IDs de usuarios existentes.

## Endpoints

Base: http://localhost:8085/api/notificaciones

| Método | Ruta relativa | Acceso |
|---|---|---|
| GET | / | Cliente: propias; admin: todas |
| GET | /mis-notificaciones | Autenticado: propias |
| GET | /no-leidas | Autenticado: propias no leídas |
| GET | /{id} | Dueño o admin |
| POST | / | Admin |
| PUT | /{id} | Admin |
| PATCH | /{id}/leida | Dueño |
| DELETE | /{id} | Admin |
| POST | /evento-venta | Interno: clave de ventas |

Para probar POST con admin:
```json
{"usuarioId":5,"tipo":"VENTA","mensaje":"Tu orden fue pagada"}
```
Usar el ID de un cliente real de pruebas y guardar el ID de la notificación. La respuesta 201 contiene `leida: 0`. Con token cliente, consultar `/mis-notificaciones` y hacer PATCH `/{id}/leida` sin cuerpo. Respuesta 200 con `leida: 1`. Otro cliente no puede consultar ni marcar esa notificación. PUT admin usa el mismo cuerpo de POST, conservando el destinatario. DELETE admin devuelve 204.

## Eventos de ventas (opcional por ahora)

Se incluye un receptor HTTP sencillo para respetar el dominio del informe, sin RabbitMQ ni OpenFeign en notificaciones. No está conectado automáticamente con la versión de ventas ya entregada: falta que ventas envíe el evento después de guardar correctamente su orden.

Para probar el receptor de forma manual, iniciar notificaciones con la variable `VENTAS_EVENTO_CLAVE` configurada (usar una clave aleatoria privada, diferente del JWT). Por ejemplo, en PowerShell:
```powershell
$env:VENTAS_EVENTO_CLAVE = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
mvn spring-boot:run
```
Conservar esa variable para el emisor. En Postman, POST `http://localhost:8085/api/notificaciones/evento-venta`, agregar header `X-Clave-Ventas` con ese valor y cuerpo:
```json
{"usuarioId":5,"ordenId":1,"estado":"pagada"}
```
Se aceptan estados pagada, enviada, entregada y cancelada. Sin clave configurada o con una clave incorrecta se rechaza la petición. No exponer esa clave en React. No se valida remotamente la orden; se confía en el servicio de ventas autenticado. Es un receptor académico sin garantías de entrega ni deduplicación. No envía emails ni SMS; registra notificaciones de la tienda.

No se incluyen target, src/test ni proyectos Node. Se verificó estructura de archivos, no se compiló ni ejecutó contra Oracle.
