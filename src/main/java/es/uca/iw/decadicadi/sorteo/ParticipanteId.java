package es.uca.iw.decadicadi.sorteo;

import java.io.Serializable;
import java.util.Objects;

// Clave compuesta (sorteo, agrupación)
public class ParticipanteId implements Serializable {

    private Long sorteo;
    private Long agrupacion;

    protected ParticipanteId() {
    }

    public ParticipanteId(Long sorteo, Long agrupacion) {
        this.sorteo = sorteo;
        this.agrupacion = agrupacion;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof ParticipanteId id && Objects.equals(sorteo, id.sorteo)
                && Objects.equals(agrupacion, id.agrupacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sorteo, agrupacion);
    }
}
