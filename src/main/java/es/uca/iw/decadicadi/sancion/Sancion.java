package es.uca.iw.decadicadi.sancion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.Check;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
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
import jakarta.persistence.Version;

@Entity
@Table(name = "sancion")
@Check(constraints = "puntos_penalizacion is null or puntos_penalizacion >= 0")
public class Sancion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sancion")
    private Long id;

    @Version
    private Long version;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_agrupacion", nullable = false)
    private Agrupacion agrupacion;

    @Column(name = "tipo_sancion", nullable = false, length = 50)
    private String tipo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(precision = 8, scale = 2)
    private BigDecimal puntosPenalizacion;

    @Column(nullable = false)
    private LocalDateTime fechaImposicion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoSancion estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_responsable", nullable = false, updatable = false)
    private Usuario responsable;

    protected Sancion() {
    }

    Sancion(Usuario responsable) {
        this.responsable = responsable;
    }

    void cambiarDatos(Agrupacion agrupacion, String tipo, String descripcion,
            BigDecimal puntosPenalizacion, LocalDateTime fechaImposicion, EstadoSancion estado) {
        this.agrupacion = agrupacion;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.puntosPenalizacion = puntosPenalizacion;
        this.fechaImposicion = fechaImposicion;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Agrupacion getAgrupacion() {
        return agrupacion;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPuntosPenalizacion() {
        return puntosPenalizacion;
    }

    public LocalDateTime getFechaImposicion() {
        return fechaImposicion;
    }

    public EstadoSancion getEstado() {
        return estado;
    }
}
