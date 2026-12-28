package es.uca.iw.decadicadi.publicacion;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class PublicacionException extends RuntimeException {

    public PublicacionException(String mensaje) {
        super(mensaje);
    }
}
