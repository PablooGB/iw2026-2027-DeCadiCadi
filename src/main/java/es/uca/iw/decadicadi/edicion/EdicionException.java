package es.uca.iw.decadicadi.edicion;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class EdicionException extends RuntimeException {

    public EdicionException(String mensaje) {
        super(mensaje);
    }
}
