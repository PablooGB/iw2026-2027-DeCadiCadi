package es.uca.iw.decadicadi.sancion;

public enum EstadoReclamacion {
    PENDIENTE, EN_REVISION, ACEPTADA, RECHAZADA;

    public boolean resuelta() {
        return this == ACEPTADA || this == RECHAZADA;
    }
}
