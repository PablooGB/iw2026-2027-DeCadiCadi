package es.uca.iw.decadicadi.sancion;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Sin métodos de modificación: el historial no se sobrescribe
@Entity
@Table(name = "historial_reclamacion")
public class HistorialReclamacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_reclamacion", nullable = false, updatable = false)
    private Reclamacion reclamacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, updatable = false)
    private Usuario usuario;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, updatable = false, length = 50)
    private String accion;

    @Enumerated(EnumType.STRING)
    @Column(updatable = false, length = 30)
    private EstadoReclamacion estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(updatable = false, length = 30)
    private EstadoReclamacion estadoNuevo;

    @Column(updatable = false, columnDefinition = "TEXT")
    private String observaciones;

    protected HistorialReclamacion() {
    }

    HistorialReclamacion(Reclamacion reclamacion, Usuario usuario, String accion,
            EstadoReclamacion anterior, String observaciones) {
        this.reclamacion = reclamacion;
        this.usuario = usuario;
        this.accion = accion;
        this.estadoAnterior = anterior;
        this.estadoNuevo = reclamacion.getEstado();
        this.observaciones = observaciones;
        this.fecha = LocalDateTime.now();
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

    public EstadoReclamacion getEstadoAnterior() {
        return estadoAnterior;
    }

    public EstadoReclamacion getEstadoNuevo() {
        return estadoNuevo;
    }

    public String getObservaciones() {
        return observaciones;
    }
}
