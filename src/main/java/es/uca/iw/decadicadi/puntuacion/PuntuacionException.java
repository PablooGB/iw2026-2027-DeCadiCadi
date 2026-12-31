package es.uca.iw.decadicadi.puntuacion;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class PuntuacionException extends RuntimeException {

    public PuntuacionException(String mensaje) {
        super(mensaje);
    }
}
