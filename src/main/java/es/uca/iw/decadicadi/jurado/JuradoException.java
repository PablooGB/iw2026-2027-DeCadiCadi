package es.uca.iw.decadicadi.jurado;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class JuradoException extends RuntimeException {

    public JuradoException(String mensaje) {
        super(mensaje);
    }
}
