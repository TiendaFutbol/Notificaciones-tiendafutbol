package cl.tienda.ms.notificaciones.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;

@Entity
@Table(name = "notificaciones")
@Getter
@Setter
@NoArgsConstructor
public class Notificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(nullable = false, length = 50)
    private String tipo;
    @Column(nullable = false, length = 500)
    private String mensaje;
    @Column(nullable = false, columnDefinition = "NUMBER(1)")
    private Integer leida = 0;
    private OffsetDateTime fecha;
}
