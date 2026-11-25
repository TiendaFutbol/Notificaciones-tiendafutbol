package cl.tienda.ms.notificaciones.repository;
import cl.tienda.ms.notificaciones.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
    List<Notificacion> findByUsuarioIdAndLeidaOrderByFechaDesc(Long usuarioId, Integer leida);
}
