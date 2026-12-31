package es.uca.iw.decadicadi.repertorio;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "repertorio")
public class Repertorio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_repertorio")
    private Long id;

    // unique: una agrupación no puede tener dos repertorios
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_agrupacion", nullable = false, unique = true)
    private Agrupacion agrupacion;

    protected Repertorio() {
    }

    Repertorio(Agrupacion agrupacion) {
        this.agrupacion = agrupacion;
    }

    public Agrupacion getAgrupacion() {
        return agrupacion;
    }

    public Long getId() {
        return id;
    }
}
