package cl.tienda.ms.notificaciones.dto;
import jakarta.validation.constraints.*;

public record EventoVentaRequest(
    @NotNull @Positive Long usuarioId,
    @NotNull @Positive Long ordenId,
    @NotBlank @Pattern(regexp = "pagada|enviada|entregada|cancelada") String estado
) {}
