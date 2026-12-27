
package es.uca.iw.decadicadi.agrupacion;

import java.util.List;
import java.util.Objects;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionRepository;
import es.uca.iw.decadicadi.modalidad.Modalidad;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AgrupacionService {

    private final AgrupacionRepository agrupaciones;
    private final EdicionRepository ediciones;

    public AgrupacionService(AgrupacionRepository agrupaciones, EdicionRepository ediciones) {
        this.agrupaciones = agrupaciones;
        this.ediciones = ediciones;
    }

    public List<Agrupacion> listar(Integer anio) {
        if (anio == null) {
            throw new AgrupacionException("Selecciona una edición");
        }
        return agrupaciones.findByEdicionAnioOrderByNombreAsc(anio);
    }

    // id == null significa alta
    @Transactional
    public Agrupacion guardar(Long id, Integer anio, String nombre, Modalidad modalidad) {
        if (anio == null || modalidad == null) {
            throw new AgrupacionException("Selecciona una edición y una modalidad");
        }

        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 150) {
            throw new AgrupacionException(
                    "El nombre es obligatorio y no puede superar los 150 caracteres");
        }

        String limpio = nombre.strip();

        Agrupacion agrupacion;
        if (id == null) {
            Edicion edicion = ediciones.findById(anio)
                    .orElseThrow(() -> new AgrupacionException("La edición no existe"));

            agrupacion = new Agrupacion(edicion, limpio, modalidad);
        } else {
            agrupacion = agrupaciones.findById(id)
                    .orElseThrow(() -> new AgrupacionException("La agrupación no existe"));

            if (!Objects.equals(agrupacion.getEdicion().getAnio(), anio)) {
                throw new AgrupacionException(
                        "La agrupación no pertenece a la edición seleccionada");
            }

            agrupacion.cambiarDatos(limpio, modalidad);
        }

        boolean repetida = listar(anio).stream()
                .anyMatch(a -> !Objects.equals(a.getId(), id)
                        && a.getNombre().equalsIgnoreCase(limpio));

        if (repetida) {
            throw new AgrupacionException(
                    "Ya existe una agrupación con ese nombre en esta edición");
        }

        return agrupaciones.save(agrupacion);
    }
}
