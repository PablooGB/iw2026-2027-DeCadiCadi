
package es.uca.iw.decadicadi.agrupacion;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.modalidad.Modalidad;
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
import jakarta.persistence.Version;

@Entity
@Table(name = "agrupacion",
        uniqueConstraints = @UniqueConstraint(columnNames = { "nombre", "anio" }))
public class Agrupacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_agrupacion")
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Modalidad modalidad;

    @ManyToOne(optional = false)
    @JoinColumn(name = "anio", nullable = false)
    private Edicion edicion;

    protected Agrupacion() {
    }

    public Agrupacion(Edicion edicion, String nombre, Modalidad modalidad) {
        this.edicion = edicion;
        this.nombre = nombre;
        this.modalidad = modalidad;
    }

    public void cambiarDatos(String nombre, Modalidad modalidad) {
        this.nombre = nombre;
        this.modalidad = modalidad;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public Edicion getEdicion() {
        return edicion;
    }
}

