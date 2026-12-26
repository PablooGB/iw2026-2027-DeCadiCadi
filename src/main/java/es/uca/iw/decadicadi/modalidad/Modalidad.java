package es.uca.iw.decadicadi.modalidad;

public enum Modalidad {
    CORO("Coro"), COMPARSA("Comparsa"), CHIRIGOTA("Chirigota"), CUARTETO("Cuarteto");

    private final String texto;

    Modalidad(String texto) {
        this.texto = texto;
    }

    public String texto() {
        return texto;
    }
}
