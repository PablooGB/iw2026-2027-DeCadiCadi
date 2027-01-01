package es.uca.iw.decadicadi.clasificacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.fase.Fase;
import jakarta.persistence.*;

@Entity
@Table(name = "clasificacion", uniqueConstraints =
        @UniqueConstraint(columnNames = { "id_fase", "id_agrupacion" }))
public class Clasificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_clasificacion")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_fase", nullable = false)
    private Fase fase;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_agrupacion", nullable = false)
    private Agrupacion agrupacion;

    @Column(nullable = false)
    private int posicion;

    @Column(name = "puntuacion_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "puntuacion_acumulada", nullable = false, precision = 10, scale = 2)
    private BigDecimal acumulada;

    @Column(name = "fecha_calculo", nullable = false)
    private LocalDateTime fechaCalculo = LocalDateTime.now();

    @Column(nullable = false)
    private boolean clasifica;

    // Justificación del resultado y parámetros aplicados al calcularlo
    @Column(nullable = false, columnDefinition = "text")
    private String detalle;

    protected Clasificacion() {
    }

    Clasificacion(Fase fase, Agrupacion agrupacion, int posicion, BigDecimal total,
            BigDecimal acumulada, boolean clasifica, String detalle) {
        this.fase = fase;
        this.agrupacion = agrupacion;
        this.posicion = posicion;
        this.total = total;
        this.acumulada = acumulada;
        this.clasifica = clasifica;
        this.detalle = detalle;
    }

    public Agrupacion getAgrupacion() { return agrupacion; }
    public int getPosicion() { return posicion; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getAcumulada() { return acumulada; }
    public LocalDateTime getFechaCalculo() { return fechaCalculo; }
    public boolean isClasifica() { return clasifica; }
    public String getDetalle() { return detalle; }
}
