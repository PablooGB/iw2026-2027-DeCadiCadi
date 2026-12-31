package es.uca.iw.decadicadi.sorteo;

// Error de negocio con un mensaje que se puede mostrar al usuario
public class SorteoException extends RuntimeException {

    public SorteoException(String mensaje) {
        super(mensaje);
    }
}
