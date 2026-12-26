package es.uca.iw.decadicadi.modalidad;

import es.uca.iw.decadicadi.edicion.Edicion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "regla_modalidad",
        uniqueConstraints = @UniqueConstraint(columnNames = { "anio", "modalidad", "nombre" }))
public class ReglaModalidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_regla")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "anio", nullable = false)
    private Edicion edicion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Modalidad modalidad;

    @Column(nullable = false, length = 100)
    private String nombre;

    private String descripcion;

    @Column(nullable = false, length = 100)
    private String valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoValor tipoValor;

    protected ReglaModalidad() {
    }

    ReglaModalidad(Edicion edicion) {
        this.edicion = edicion;
    }

    void configurar(Modalidad modalidad, String nombre, String descripcion, String valor,
            TipoValor tipoValor) {
        this.modalidad = modalidad;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.valor = valor;
        this.tipoValor = tipoValor;
    }

    public Long getId() {
        return id;
    }

    public Edicion getEdicion() {
        return edicion;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getValor() {
        return valor;
    }

    public TipoValor getTipoValor() {
        return tipoValor;
    }
}
