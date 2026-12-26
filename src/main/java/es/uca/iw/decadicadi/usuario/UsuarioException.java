package es.uca.iw.decadicadi.usuario;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class UsuarioException extends RuntimeException {

    public UsuarioException(String mensaje) {
        super(mensaje);
    }
}
