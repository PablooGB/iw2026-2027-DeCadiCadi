package es.uca.iw.decadicadi.entidad;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

// Clave compuesta (usuario, entidad) del modelo relacional
public class UsuarioEntidadId implements Serializable {

    private UUID usuario;
    private Long entidad;

    protected UsuarioEntidadId() {
    }

    public UsuarioEntidadId(UUID usuario, Long entidad) {
        this.usuario = usuario;
        this.entidad = entidad;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof UsuarioEntidadId otro
                && Objects.equals(usuario, otro.usuario)
                && Objects.equals(entidad, otro.entidad);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuario, entidad);
    }
}
