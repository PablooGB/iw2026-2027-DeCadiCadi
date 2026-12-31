package es.uca.iw.decadicadi.puntuacion;

import java.math.BigDecimal;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import jakarta.persistence.*;

@Entity
@Table(name = "criterio_puntuacion", uniqueConstraints =
        @UniqueConstraint(columnNames = { "anio", "modalidad", "nombre", "aspecto" }))
public class CriterioPuntuacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_criterio")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "anio", nullable = false)
    private Edicion edicion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Modalidad modalidad;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String aspecto;

    private String descripcion;

    @Column(name = "puntuacion_maxima", nullable = false, precision = 8, scale = 2)
    private BigDecimal maxima;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal coeficiente;

    @Column(nullable = false)
    private int orden;

    protected CriterioPuntuacion() {
    }

    CriterioPuntuacion(Edicion edicion, Modalidad modalidad) {
        this.edicion = edicion;
        this.modalidad = modalidad;
    }

    void cambiarDatos(String nombre, String aspecto, String descripcion, BigDecimal maxima,
            BigDecimal coeficiente, int orden) {
        this.nombre = nombre;
        this.aspecto = aspecto;
        this.descripcion = descripcion;
        this.maxima = maxima;
        this.coeficiente = coeficiente;
        this.orden = orden;
    }

    public Long getId() { return id; }
    public Edicion getEdicion() { return edicion; }
    public Modalidad getModalidad() { return modalidad; }
    public String getNombre() { return nombre; }
    public String getAspecto() { return aspecto; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getMaxima() { return maxima; }
    public BigDecimal getCoeficiente() { return coeficiente; }
    public int getOrden() { return orden; }
}
