
package es.uca.iw.decadicadi.participacion;

import java.time.LocalDateTime;
import java.util.UUID;

import es.uca.iw.decadicadi.usuario.Usuario;
import jakarta.persistence.*;

@Entity
@Table(name = "historial_participacion")
public class HistorialParticipacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
        @JoinColumn(name = "id_persona", referencedColumnName = "id_persona"),
        @JoinColumn(name = "id_agrupacion", referencedColumnName = "id_agrupacion")
    })
    private Participacion participacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", referencedColumnName = "id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 30)
    private String accion;

    @Column(columnDefinition = "TEXT")
    private String datosAnteriores;

    @Column(columnDefinition = "TEXT")
    private String datosNuevos;

    protected HistorialParticipacion() {
    }

    public HistorialParticipacion(
            Participacion participacion,
            Usuario usuario,
            String accion,
            String datosAnteriores,
            String datosNuevos) {
        this.participacion = participacion;
        this.usuario = usuario;
        this.fecha = LocalDateTime.now();
        this.accion = accion;
        this.datosAnteriores = datosAnteriores;
        this.datosNuevos = datosNuevos;
    }

    public Long getId() {
        return id;
    }

    public Participacion getParticipacion() {
        return participacion;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getAccion() {
        return accion;
    }

    public String getDatosAnteriores() {
        return datosAnteriores;
    }

    public String getDatosNuevos() {
        return datosNuevos;
    }
}
