
package es.uca.iw.decadicadi.participacion;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

@Embeddable
public class DetalleParticipacionId implements Serializable {

    @Embedded
    private ParticipacionId participacionId;

    @Column(name = "id_tipo_participacion")
    private Long idTipoParticipacion;

    protected DetalleParticipacionId() {
        // Constructor requerido por JPA
    }

    public DetalleParticipacionId(
            ParticipacionId participacionId,
            Long idTipoParticipacion) {
        this.participacionId = participacionId;
        this.idTipoParticipacion = idTipoParticipacion;
    }

    public ParticipacionId getParticipacionId() {
        return participacionId;
    }

    public Long getIdTipoParticipacion() {
        return idTipoParticipacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DetalleParticipacionId that)) return false;
        return Objects.equals(participacionId, that.participacionId)
                && Objects.equals(idTipoParticipacion, that.idTipoParticipacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(participacionId, idTipoParticipacion);
    }
}
