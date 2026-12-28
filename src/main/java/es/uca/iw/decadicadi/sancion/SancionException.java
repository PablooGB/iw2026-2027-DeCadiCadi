package es.uca.iw.decadicadi.sancion;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class SancionException extends RuntimeException {

    public SancionException(String mensaje) {
        super(mensaje);
    }
}
