package es.uca.iw.decadicadi.repertorio;

public enum TipoComposicion {
    PRESENTACION("Presentación"), PASODOBLE("Pasodoble"), TANGO("Tango"), CUPLE("Cuplé"),
    ESTRIBILLO("Estribillo"), POPURRI("Popurrí"), PARODIA("Parodia"), OTRA("Otra");

    private final String texto;

    TipoComposicion(String texto) {
        this.texto = texto;
    }

    public String texto() {
        return texto;
    }
}
