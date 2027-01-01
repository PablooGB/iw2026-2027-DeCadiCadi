package es.uca.iw.decadicadi.clasificacion;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class ClasificacionException extends RuntimeException {

    public ClasificacionException(String mensaje) {
        super(mensaje);
    }
}
