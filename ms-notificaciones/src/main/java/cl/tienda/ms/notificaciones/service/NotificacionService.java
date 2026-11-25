package cl.tienda.ms.notificaciones.service;
import cl.tienda.ms.notificaciones.model.*;
import cl.tienda.ms.notificaciones.dto.*;
import cl.tienda.ms.notificaciones.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificacionService {
    private final NotificacionRepository repository;
    public List<Notificacion> listar(Long usuarioId, boolean admin) {
        return admin ? repository.findAll() : repository.findByUsuarioIdOrderByFechaDesc(usuarioId);
    }
    public List<Notificacion> misNotificaciones(Long usuarioId) {
        return repository.findByUsuarioIdOrderByFechaDesc(usuarioId);
    }
    public List<Notificacion> noLeidas(Long usuarioId) {
        return repository.findByUsuarioIdAndLeidaOrderByFechaDesc(usuarioId, 0);
    }
    public Notificacion buscar(Long id, Long usuarioId, boolean admin) {
        Notificacion n = obtener(id);
        validarDueño(n, usuarioId, admin);
        return n;
    }
    public Notificacion crear(NotificacionRequest request) {
        Notificacion n = new Notificacion();
        n.setUsuarioId(request.usuarioId());
        n.setTipo(request.tipo().trim());
        n.setMensaje(request.mensaje().trim());
        n.setLeida(0);
        n.setFecha(OffsetDateTime.now());
        return repository.save(n);
    }
    public Notificacion actualizar(Long id, NotificacionRequest request) {
        Notificacion n = obtener(id);
        // Una notificación no cambia de destinatario.
        if (!n.getUsuarioId().equals(request.usuarioId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes cambiar el destinatario");
        }
        n.setTipo(request.tipo().trim());
        n.setMensaje(request.mensaje().trim());
        return repository.save(n);
    }
    public Notificacion marcarLeida(Long id, Long usuarioId) {
        Notificacion n = obtener(id);
        validarDueño(n, usuarioId, false);
        n.setLeida(1);
        return repository.save(n);
    }
    public void eliminar(Long id) { repository.delete(obtener(id)); }
    private Notificacion obtener(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificación no encontrada"));
    }
    private void validarDueño(Notificacion n, Long usuarioId, boolean admin) {
        if (!admin && !n.getUsuarioId().equals(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Notificación de otro usuario");
        }
    }
}
