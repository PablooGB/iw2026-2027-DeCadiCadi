package es.uca.iw.decadicadi.fase;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class FaseException extends RuntimeException {

    public FaseException(String mensaje) {
        super(mensaje);
    }
}
