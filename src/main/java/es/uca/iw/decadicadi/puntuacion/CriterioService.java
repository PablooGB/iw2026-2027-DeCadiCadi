package es.uca.iw.decadicadi.puntuacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionRepository;
import es.uca.iw.decadicadi.modalidad.Modalidad;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class CriterioService {

    private final CriterioRepository criterios;
    private final DetalleRepository detalles;
    private final EdicionRepository ediciones;

    public CriterioService(CriterioRepository criterios, DetalleRepository detalles,
            EdicionRepository ediciones) {
        this.criterios = criterios;
        this.detalles = detalles;
        this.ediciones = ediciones;
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<CriterioPuntuacion> listar(Integer anio, Modalidad modalidad) {
        return criterios.findByEdicionAnioAndModalidadOrderByOrdenAsc(anio, modalidad);
    }

    // id == null significa alta
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public CriterioPuntuacion guardar(Long id, Integer anio, Modalidad modalidad,
            String nombre, String aspecto, String descripcion, BigDecimal maxima,
            BigDecimal coeficiente, Integer orden) {
        if (vacio(nombre) || nombre.length() > 100 || vacio(aspecto) || aspecto.length() > 50
                || (descripcion != null && descripcion.length() > 255)) {
            throw new PuntuacionException("Nombre y aspecto son obligatorios; revisa longitudes");
        }
        if (maxima == null || maxima.signum() <= 0 || coeficiente == null
                || coeficiente.signum() < 0 || orden == null || orden < 1) {
            throw new PuntuacionException(
                    "Máxima y orden mayores que cero; coeficiente no negativo");
        }
        CriterioPuntuacion criterio;
        if (id == null) {
            criterio = new CriterioPuntuacion(ediciones.findById(anio)
                    .orElseThrow(() -> new PuntuacionException("La edición no existe")),
                    modalidad);
        } else {
            if (detalles.existsByCriterioId(id)) {
                throw new PuntuacionException("No se puede cambiar un criterio ya puntuado");
            }
            criterio = criterios.findById(id)
                    .orElseThrow(() -> new PuntuacionException("El criterio no existe"));
        }
        boolean repetido = listar(anio, criterio.getModalidad()).stream()
                .anyMatch(c -> !Objects.equals(c.getId(), id)
                        && c.getNombre().equalsIgnoreCase(nombre.strip())
                        && c.getAspecto().equalsIgnoreCase(aspecto.strip()));
        if (repetido) {
            throw new PuntuacionException("Ese criterio y aspecto ya existen");
        }
        criterio.cambiarDatos(nombre.strip(), aspecto.strip(), descripcion, maxima,
                coeficiente, orden);
        return criterios.save(criterio);
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
