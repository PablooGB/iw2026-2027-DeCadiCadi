package es.uca.iw.decadicadi.puntuacion;

import java.math.BigDecimal;

import jakarta.persistence.*;

@Entity
@IdClass(DetalleId.class)
@Table(name = "detalle_puntuacion")
public class DetallePuntuacion {

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_puntuacion")
    private Puntuacion puntuacion;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_criterio")
    private CriterioPuntuacion criterio;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal nota;

    @Column(length = 500)
    private String observaciones;

    protected DetallePuntuacion() {
    }

    DetallePuntuacion(Puntuacion puntuacion, CriterioPuntuacion criterio) {
        this.puntuacion = puntuacion;
        this.criterio = criterio;
    }

    void anotar(BigDecimal nota) {
        this.nota = nota;
    }

    public CriterioPuntuacion getCriterio() { return criterio; }
    public BigDecimal getNota() { return nota; }
}
