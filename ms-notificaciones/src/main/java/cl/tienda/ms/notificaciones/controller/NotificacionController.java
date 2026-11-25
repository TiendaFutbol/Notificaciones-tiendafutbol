package cl.tienda.ms.notificaciones.controller;
import cl.tienda.ms.notificaciones.model.*;
import cl.tienda.ms.notificaciones.dto.*;
import cl.tienda.ms.notificaciones.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
@Tag(name = "Notificacion")
public class NotificacionController {
    private final NotificacionService service;

    @Value("${app.ventas.evento-clave:}")
    private String claveVentas;

    @PostMapping("/evento-venta")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Recibir evento de ventas (uso interno)")
    public Notificacion eventoVenta(@RequestHeader(value = "X-Clave-Ventas", required = false) String clave,
            @Valid @RequestBody EventoVentaRequest request) {
        if (claveVentas.isBlank() || clave == null || !MessageDigest.isEqual(
                claveVentas.getBytes(StandardCharsets.UTF_8), clave.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Clave de ventas inválida");
        }
        return service.crear(new NotificacionRequest(request.usuarioId(), "VENTA",
                "La orden " + request.ordenId() + " está " + request.estado()));
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar notificaciones según el rol")
    public List<Notificacion> listar(@AuthenticationPrincipal Long usuarioId, Authentication auth) {
        return service.listar(usuarioId, esAdmin(auth));
    }
    @GetMapping("/mis-notificaciones")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mis notificaciones")
    public List<Notificacion> propias(@AuthenticationPrincipal Long usuarioId) { return service.misNotificaciones(usuarioId); }
    @GetMapping("/no-leidas")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mis notificaciones no leídas")
    public List<Notificacion> noLeidas(@AuthenticationPrincipal Long usuarioId) { return service.noLeidas(usuarioId); }
    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Buscar notificación")
    public Notificacion buscar(@PathVariable("id") Long id, @AuthenticationPrincipal Long usuarioId, Authentication auth) {
        return service.buscar(id, usuarioId, esAdmin(auth));
    }
    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear notificación")
    public Notificacion crear(@Valid @RequestBody NotificacionRequest request) { return service.crear(request); }
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar notificación")
    public Notificacion actualizar(@PathVariable("id") Long id, @Valid @RequestBody NotificacionRequest request) {
        return service.actualizar(id, request);
    }
    @PatchMapping("/{id}/leida")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Marcar mi notificación como leída")
    public Notificacion marcarLeida(@PathVariable("id") Long id, @AuthenticationPrincipal Long usuarioId) {
        return service.marcarLeida(id, usuarioId);
    }
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar notificación")
    public void eliminar(@PathVariable("id") Long id) { service.eliminar(id); }
    private boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
