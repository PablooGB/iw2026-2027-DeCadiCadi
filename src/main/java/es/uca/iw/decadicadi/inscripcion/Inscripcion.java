package es.uca.iw.decadicadi.inscripcion;

import java.time.LocalDateTime;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.entidad.Entidad;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "inscripcion")
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inscripcion")
    private Long id;

    @Version
    private Long version;

    // unique: una agrupación tiene como máximo una inscripción
    @OneToOne(optional = false)
    @JoinColumn(name = "id_agrupacion", nullable = false, unique = true)
    private Agrupacion agrupacion;

    // Una entidad puede tener muchas inscripciones
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_entidad", nullable = false)
    private Entidad entidad;

    @Column(nullable = false)
    private LocalDateTime fechaInscripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoInscripcion estado;

    private LocalDateTime fechaValidacion;

    @Column(columnDefinition = "text")
    private String motivoRechazo;

    protected Inscripcion() {
    }

    Inscripcion(Agrupacion agrupacion, Entidad entidad) {
        this.agrupacion = agrupacion;
        this.entidad = entidad;
        this.fechaInscripcion = LocalDateTime.now();
        this.estado = EstadoInscripcion.PENDIENTE;
    }

    void cambiarEstado(EstadoInscripcion nuevo, String motivo) {
        estado = nuevo;
        motivoRechazo = motivo;
        fechaValidacion = nuevo == EstadoInscripcion.VALIDADA ? LocalDateTime.now() : null;
    }

    public Long getId() {
        return id;
    }

    public Agrupacion getAgrupacion() {
        return agrupacion;
    }

    public Entidad getEntidad() {
        return entidad;
    }

    public LocalDateTime getFechaInscripcion() {
        return fechaInscripcion;
    }

    public EstadoInscripcion getEstado() {
        return estado;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }
}
