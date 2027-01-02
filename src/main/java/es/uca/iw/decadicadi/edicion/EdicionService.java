
package es.uca.iw.decadicadi.edicion;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EdicionService {

    private final EdicionRepository ediciones;

    public EdicionService(EdicionRepository ediciones) {
        this.ediciones = ediciones;
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<Edicion> listar() {
        return ediciones.findAllByOrderByAnioDesc();
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public Edicion crear(Integer anio, String denominacion, EstadoEdicion estado) {
        if (anio == null || anio < 1800 || anio > 2100) {
            throw new EdicionException("El año debe estar entre 1800 y 2100");
        }
        if (ediciones.existsById(anio)) {
            throw new EdicionException("Ya existe la edición de " + anio);
        }
        return ediciones.save(new Edicion(anio, validar(denominacion, estado), estado));
    }

    // El año no se puede cambiar: es el identificador
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public void actualizar(Integer anio, String denominacion, EstadoEdicion estado) {
        Edicion edicion = ediciones.findById(anio)
                .orElseThrow(() -> new EdicionException("La edición no existe"));
        edicion.cambiarDatos(validar(denominacion, estado), estado);
    }

    private String validar(String denominacion, EstadoEdicion estado) {
        if (denominacion == null || denominacion.isBlank()
                || denominacion.strip().length() > 100) {
            throw new EdicionException("La denominación es obligatoria (máximo 100 caracteres)");
        }
        if (estado == null) {
            throw new EdicionException("Selecciona un estado");
        }
        return denominacion.strip();
    }
}
