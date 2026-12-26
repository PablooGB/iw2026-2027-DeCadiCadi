package es.uca.iw.decadicadi.fase;

import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import es.uca.iw.decadicadi.edicion.Edicion;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "fase", uniqueConstraints = @UniqueConstraint(columnNames = { "edicion_anio", "tipo" }))
public class Fase {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "edicion_anio", nullable = false)
    private Edicion edicion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoFase tipo;

    protected Fase() {
    }

    public Fase(Edicion edicion, TipoFase tipo) {
        this.edicion = edicion;
        this.tipo = tipo;
    }

    public void cambiarTipo(TipoFase tipo) {
        this.tipo = tipo;
    }

    public UUID getId() {
        return id;
    }

    public Edicion getEdicion() {
        return edicion;
    }

    public TipoFase getTipo() {
        return tipo;
    }
}
