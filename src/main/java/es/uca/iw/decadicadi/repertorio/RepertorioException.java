package es.uca.iw.decadicadi.repertorio;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class RepertorioException extends RuntimeException {

    public RepertorioException(String mensaje) {
        super(mensaje);
    }
}
