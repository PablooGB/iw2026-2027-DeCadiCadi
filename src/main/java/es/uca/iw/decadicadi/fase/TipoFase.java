package es.uca.iw.decadicadi.fase;

// El orden de las constantes es el orden del concurso
public enum TipoFase {
    CLASIFICATORIA("Clasificatoria"),
    CUARTOS("Cuartos de final"),
    SEMIFINAL("Semifinales"),
    FINAL("Final");

    private final String texto;

    TipoFase(String texto) {
        this.texto = texto;
    }

    public String texto() {
        return texto;
    }
}
