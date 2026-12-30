
package es.uca.iw.decadicadi.participacion;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.persona.Persona;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "participacion")
public class Participacion {

    @EmbeddedId
    private ParticipacionId id;

    @MapsId("idPersona")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    @MapsId("idAgrupacion")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_agrupacion", nullable = false)
    private Agrupacion agrupacion;

    @Column(nullable = false)
    private boolean activa = true;

    protected Participacion() {
    }

    public Participacion(Persona persona, Agrupacion agrupacion) {
        this.persona = persona;
        this.agrupacion = agrupacion;
        this.id = new ParticipacionId(
                persona.getId(), agrupacion.getId());
    }

    public void darDeBaja() {
        this.activa = false;
    }

    public void reactivar() {
        this.activa = true;
    }

    public ParticipacionId getId() {
        return id;
    }

    public Persona getPersona() {
        return persona;
    }

    public Agrupacion getAgrupacion() {
        return agrupacion;
    }

    public boolean isActiva() {
        return activa;
    }
}
