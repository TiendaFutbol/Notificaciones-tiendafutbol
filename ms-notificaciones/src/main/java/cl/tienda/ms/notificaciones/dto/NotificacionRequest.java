package cl.tienda.ms.notificaciones.dto;
import jakarta.validation.constraints.*;


public record NotificacionRequest(
    @NotNull @Positive Long usuarioId,
    @NotBlank @Size(max = 50) String tipo,
    @NotBlank @Size(max = 500) String mensaje
) {}
