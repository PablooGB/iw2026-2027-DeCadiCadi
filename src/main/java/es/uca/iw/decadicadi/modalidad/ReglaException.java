package es.uca.iw.decadicadi.modalidad;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class ReglaException extends RuntimeException {

    public ReglaException(String mensaje) {
        super(mensaje);
    }
}
