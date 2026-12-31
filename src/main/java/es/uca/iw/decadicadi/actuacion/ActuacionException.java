package es.uca.iw.decadicadi.actuacion;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class ActuacionException extends RuntimeException {

    public ActuacionException(String mensaje) {
        super(mensaje);
    }
}
