package es.uca.iw.decadicadi.actuacion;

import es.uca.iw.decadicadi.repertorio.Composicion;
import es.uca.iw.decadicadi.repertorio.VersionComposicion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@IdClass(InterpretacionId.class)
@Table(name = "composicion_actuacion", uniqueConstraints =
        @UniqueConstraint(columnNames = { "id_actuacion", "orden_interpretacion" }))
public class Interpretacion {

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_actuacion")
    private Actuacion actuacion;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_composicion")
    private Composicion composicion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_version", nullable = false)
    private VersionComposicion version;

    @Column(name = "orden_interpretacion", nullable = false)
    private int orden;

    private String observaciones;

    protected Interpretacion() {
    }

    Interpretacion(Actuacion actuacion, Composicion composicion) {
        this.actuacion = actuacion;
        this.composicion = composicion;
    }

    void cambiarDatos(VersionComposicion version, int orden, String observaciones) {
        this.version = version;
        this.orden = orden;
        this.observaciones = observaciones;
    }

    public Composicion getComposicion() {
        return composicion;
    }

    public VersionComposicion getVersion() {
        return version;
    }

    public int getOrden() {
        return orden;
    }

    public String getObservaciones() {
        return observaciones;
    }
}
