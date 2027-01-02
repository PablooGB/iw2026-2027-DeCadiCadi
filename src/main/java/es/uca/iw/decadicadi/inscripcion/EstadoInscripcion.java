package es.uca.iw.decadicadi.inscripcion;

public enum EstadoInscripcion {
    PENDIENTE("Pendiente"), EN_CORRECCION("En corrección"), VALIDADA("Validada"),
    RECHAZADA("Rechazada");

    private final String texto;

    EstadoInscripcion(String texto) {
        this.texto = texto;
    }

    public String texto() {
        return texto;
    }
}
