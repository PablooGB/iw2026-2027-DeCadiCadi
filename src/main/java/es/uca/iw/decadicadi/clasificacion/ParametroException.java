package es.uca.iw.decadicadi.clasificacion;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class ParametroException extends RuntimeException {

    public ParametroException(String mensaje) {
        super(mensaje);
    }
}
