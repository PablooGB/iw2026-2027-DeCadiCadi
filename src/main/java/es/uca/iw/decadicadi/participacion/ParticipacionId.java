
package es.uca.iw.decadicadi.participacion;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ParticipacionId implements Serializable {

    @Column(name = "id_persona")
    private Long idPersona;

    @Column(name = "id_agrupacion")
    private Long idAgrupacion;

    protected ParticipacionId() {
        // Constructor requerido por JPA
    }

    public ParticipacionId(Long idPersona, Long idAgrupacion) {
        this.idPersona = idPersona;
        this.idAgrupacion = idAgrupacion;
    }

    public Long getIdPersona() {
        return idPersona;
    }

    public Long getIdAgrupacion() {
        return idAgrupacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParticipacionId that)) return false;
        return Objects.equals(idPersona, that.idPersona)
                && Objects.equals(idAgrupacion, that.idAgrupacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPersona, idAgrupacion);
    }
}
