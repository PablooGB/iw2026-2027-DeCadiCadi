package es.uca.iw.decadicadi.modalidad;

import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import es.uca.iw.decadicadi.edicion.Edicion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "regla_modalidad",
        uniqueConstraints = @UniqueConstraint(columnNames = { "edicion_anio", "modalidad" }))
public class ReglaModalidad {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "edicion_anio", nullable = false)
    private Edicion edicion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Modalidad modalidad;

    private int minComponentes;
    private int maxComponentes;
    private int maxFigurantes;
    private boolean conCuartos;

    protected ReglaModalidad() {
    }

    ReglaModalidad(Edicion edicion, Modalidad modalidad) {
        this.edicion = edicion;
        this.modalidad = modalidad;
    }

    void configurar(int min, int max, int figurantes, boolean cuartos) {
        this.minComponentes = min;
        this.maxComponentes = max;
        this.maxFigurantes = figurantes;
        this.conCuartos = cuartos;
    }

    public Edicion getEdicion() {
        return edicion;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public int getMinComponentes() {
        return minComponentes;
    }

    public int getMaxComponentes() {
        return maxComponentes;
    }

    public int getMaxFigurantes() {
        return maxFigurantes;
    }

    public boolean isConCuartos() {
        return conCuartos;
    }
}
