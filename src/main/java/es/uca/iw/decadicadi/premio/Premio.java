package es.uca.iw.decadicadi.premio;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.hibernate.annotations.Check;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.entidad.Entidad;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "premio")
@Check(constraints = "importe is null or importe >= 0")
public class Premio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_premio")
    private Long id;

    @Version
    private Long version;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_agrupacion", nullable = false)
    private Agrupacion agrupacion;

    // Entidad beneficiaria, opcional
    @ManyToOne
    @JoinColumn(name = "id_entidad")
    private Entidad entidad;

    @Column(nullable = false, length = 150)
    private String nombre;

    private String descripcion;

    @Column(name = "tipo_premio", nullable = false, length = 50)
    private String tipo;

    @Column(nullable = false)
    private LocalDate fechaConcesion;

    @Column(precision = 10, scale = 2)
    private BigDecimal importe;

    protected Premio() {
    }

    static Premio nuevo() {
        return new Premio();
    }

    void cambiarDatos(Agrupacion agrupacion, Entidad entidad, String nombre, String descripcion,
            String tipo, LocalDate fechaConcesion, BigDecimal importe) {
        this.agrupacion = agrupacion;
        this.entidad = entidad;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.fechaConcesion = fechaConcesion;
        this.importe = importe;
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

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDate getFechaConcesion() {
        return fechaConcesion;
    }

    public BigDecimal getImporte() {
        return importe;
    }
}
