# ms-notificaciones

Microservicio de notificaciones de la tienda TikiTaka. Maneja los avisos que reciben los usuarios.

## Tecnologías

- Java 17
- Spring Boot 3.5.8
- Spring Data JPA
- Spring Security con JWT
- Oracle
- Swagger (springdoc)

## Cómo ejecutar

1. Tener Oracle corriendo y el usuario `C##ms_notificaciones` creado.
2. Abrir la carpeta en VS Code o IntelliJ.
3. Ejecutar `MsNotificacionesApplication.java` o usar:

```
mvn spring-boot:run
```

El servicio queda en el puerto **8085**.

## Documentación

Swagger: http://localhost:8085/swagger-ui.html
