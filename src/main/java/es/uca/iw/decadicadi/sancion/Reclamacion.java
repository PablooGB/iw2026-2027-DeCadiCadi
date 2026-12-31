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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "reclamacion")
public class Reclamacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reclamacion")
    private Long id;

    @Version
    private Long version;

    // unique: una sanción admite como mucho una reclamación
    @OneToOne(optional = false)
    @JoinColumn(name = "id_sancion", nullable = false, unique = true, updatable = false)
    private Sancion sancion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_reclamante", nullable = false, updatable = false)
    private Usuario reclamante;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaPresentacion;

    @Column(nullable = false, updatable = false, columnDefinition = "TEXT")
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoReclamacion estado;

    @Column(columnDefinition = "TEXT")
    private String resolucion;

    private LocalDateTime fechaResolucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_resolutor")
    private Usuario resolutor;

    protected Reclamacion() {
    }

    Reclamacion(Sancion sancion, Usuario reclamante, String motivo) {
        this.sancion = sancion;
        this.reclamante = reclamante;
        this.motivo = motivo;
        this.estado = EstadoReclamacion.PENDIENTE;
        this.fechaPresentacion = LocalDateTime.now();
    }

    void revisar() {
        this.estado = EstadoReclamacion.EN_REVISION;
    }

    void resolver(EstadoReclamacion estado, String resolucion, Usuario resolutor) {
        this.estado = estado;
        this.resolucion = resolucion;
        this.resolutor = resolutor;
        this.fechaResolucion = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Sancion getSancion() {
        return sancion;
    }

    public Usuario getReclamante() {
        return reclamante;
    }

    public LocalDateTime getFechaPresentacion() {
        return fechaPresentacion;
    }

    public String getMotivo() {
        return motivo;
    }

    public EstadoReclamacion getEstado() {
        return estado;
    }

    public String getResolucion() {
        return resolucion;
    }
}
