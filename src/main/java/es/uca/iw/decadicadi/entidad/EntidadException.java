package es.uca.iw.decadicadi.entidad;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class EntidadException extends RuntimeException {

    public EntidadException(String mensaje) {
        super(mensaje);
    }
}
