package es.uca.iw.decadicadi.edicion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "edicion")
public class Edicion {

    // El año identifica la edición (modelo E-R)
    @Id
    private Integer anio;

    // Con versión nula JPA inserta y no sobrescribe una edición existente
    @Version
    private Long version;

    @Column(nullable = false, length = 100)
    private String denominacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoEdicion estado;

    protected Edicion() {
    }

    public Edicion(int anio, String denominacion, EstadoEdicion estado) {
        this.anio = anio;
        cambiarDatos(denominacion, estado);
    }

    public void cambiarDatos(String denominacion, EstadoEdicion estado) {
        this.denominacion = denominacion;
        this.estado = estado;
    }

    public Integer getAnio() {
        return anio;
    }

    public String getDenominacion() {
        return denominacion;
    }

    public EstadoEdicion getEstado() {
        return estado;
    }
}
