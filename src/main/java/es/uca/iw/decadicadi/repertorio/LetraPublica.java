package es.uca.iw.decadicadi.repertorio;

// Solo los datos que puede ver cualquiera
public record LetraPublica(Integer anio, String agrupacion, String composicion,
        TipoComposicion tipo, String letra) {
}
