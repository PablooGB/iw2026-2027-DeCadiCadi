package es.uca.iw.decadicadi.puntuacion;

import java.io.Serializable;
import java.util.Objects;

// Clave compuesta (puntuación, criterio)
public class DetalleId implements Serializable {

    private Long puntuacion;
    private Long criterio;

    protected DetalleId() {
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof DetalleId id && Objects.equals(puntuacion, id.puntuacion)
                && Objects.equals(criterio, id.criterio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(puntuacion, criterio);
    }
}
