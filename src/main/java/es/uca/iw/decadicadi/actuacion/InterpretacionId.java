package es.uca.iw.decadicadi.actuacion;

import java.io.Serializable;
import java.util.Objects;

// Clave compuesta (actuación, composición)
public class InterpretacionId implements Serializable {

    private Long actuacion;
    private Long composicion;

    protected InterpretacionId() {
    }

    public InterpretacionId(Long actuacion, Long composicion) {
        this.actuacion = actuacion;
        this.composicion = composicion;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof InterpretacionId id
                && Objects.equals(actuacion, id.actuacion)
                && Objects.equals(composicion, id.composicion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(actuacion, composicion);
    }
}
