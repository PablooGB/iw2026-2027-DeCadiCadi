package es.uca.iw.decadicadi.premio;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class PremioException extends RuntimeException {

    public PremioException(String mensaje) {
        super(mensaje);
    }
}
