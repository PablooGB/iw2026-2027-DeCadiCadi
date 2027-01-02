
package es.uca.iw.decadicadi.actuacion;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.fase.Sesion;
import es.uca.iw.decadicadi.fase.SesionRepository;
import es.uca.iw.decadicadi.repertorio.Composicion;
import es.uca.iw.decadicadi.repertorio.ComposicionRepository;
import es.uca.iw.decadicadi.repertorio.VersionComposicion;
import es.uca.iw.decadicadi.repertorio.VersionComposicionRepository;

@Service
@Transactional(readOnly = true)
public class ActuacionService {

    private final ActuacionRepository actuaciones;
    private final InterpretacionRepository interpretaciones;
    private final SesionRepository sesiones;
    private final AgrupacionRepository agrupaciones;
    private final ComposicionRepository composiciones;
    private final VersionComposicionRepository versiones;

    public ActuacionService(ActuacionRepository actuaciones,
            InterpretacionRepository interpretaciones, SesionRepository sesiones,
            AgrupacionRepository agrupaciones, ComposicionRepository composiciones,
            VersionComposicionRepository versiones) {
        this.actuaciones = actuaciones;
        this.interpretaciones = interpretaciones;
        this.sesiones = sesiones;
        this.agrupaciones = agrupaciones;
        this.composiciones = composiciones;
        this.versiones = versiones;
    }

    // Consultas: administrador y jurado
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<Actuacion> listar(Long sesionId) {
        return actuaciones.findBySesionIdOrderByOrdenAsc(sesionId);
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<Interpretacion> interpretaciones(Long actuacionId) {
        return interpretaciones.findByActuacionIdOrderByOrdenAsc(actuacionId);
    }

    // Gestión: solo administrador
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<Agrupacion> agrupacionesDe(Integer anio) {
        return agrupaciones.findByEdicionAnioOrderByNombreAsc(anio);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public Actuacion registrar(Long sesionId, Long agrupacionId, Integer orden,
            LocalTime prevista) {
        Sesion sesion = sesiones.findById(sesionId)
                .orElseThrow(() -> new ActuacionException("La sesión no existe"));
        if (agrupacionId == null) {
            throw new ActuacionException("Selecciona una agrupación");
        }
        Agrupacion agrupacion = agrupaciones.findById(agrupacionId)
                .orElseThrow(() -> new ActuacionException("La agrupación no existe"));
        if (!agrupacion.getEdicion().getAnio()
                .equals(sesion.getFase().getEdicion().getAnio())) {
            throw new ActuacionException("La agrupación es de otra edición");
        }
        if (listar(sesionId).stream()
                .anyMatch(a -> a.getAgrupacion().getId().equals(agrupacionId))) {
            throw new ActuacionException("La agrupación ya actúa en esa sesión");
        }
        comprobarOrden(sesionId, null, orden);
        Actuacion actuacion = new Actuacion(sesion, agrupacion);
        actuacion.cambiarDatos(orden, prevista, null, EstadoActuacion.PROGRAMADA);
        return actuaciones.save(actuacion);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public void modificar(Long id, Integer orden, LocalTime prevista, LocalTime real,
            EstadoActuacion estado) {
        Actuacion actuacion = buscar(id);
        comprobarOrden(actuacion.getSesion().getId(), id, orden);
        if (estado == null) {
            throw new ActuacionException("Selecciona un estado");
        }
        if (estado == EstadoActuacion.REALIZADA && interpretaciones(id).isEmpty()) {
            throw new ActuacionException("Registra antes las composiciones interpretadas");
        }
        actuacion.cambiarDatos(orden, prevista, real, estado);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public void interpretar(Long actuacionId, Long composicionId, Long versionId,
            Integer orden, String observaciones) {
        Actuacion actuacion = buscar(actuacionId);
        if (composicionId == null || versionId == null || orden == null || orden < 1) {
            throw new ActuacionException("Indica composición, versión y un orden mayor que cero");
        }
        if (observaciones != null && observaciones.length() > 255) {
            throw new ActuacionException("Las observaciones admiten 255 caracteres");
        }
        Composicion composicion = composiciones
                .findByRepertorioAgrupacionIdOrderById(actuacion.getAgrupacion().getId())
                .stream().filter(c -> c.getId().equals(composicionId)).findFirst()
                .orElseThrow(() -> new ActuacionException(
                        "La composición no es del repertorio de la agrupación"));
        VersionComposicion version = versiones
                .findByComposicionIdOrderByNumeroDesc(composicionId)
                .stream().filter(v -> v.getId().equals(versionId)).findFirst()
                .orElseThrow(() -> new ActuacionException(
                        "La versión no es de esa composición"));
        List<Interpretacion> actuales = interpretaciones(actuacionId);
        if (actuales.stream().anyMatch(i -> i.getOrden() == orden
                && !i.getComposicion().getId().equals(composicionId))) {
            throw new ActuacionException("Ese orden de interpretación ya está ocupado");
        }
        Interpretacion interpretacion = actuales.stream()
                .filter(i -> i.getComposicion().getId().equals(composicionId)).findFirst()
                .orElseGet(() -> new Interpretacion(actuacion, composicion));
        interpretacion.cambiarDatos(version, orden, observaciones);
        interpretaciones.save(interpretacion);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public void retirar(Long actuacionId, Long composicionId) {
        Actuacion actuacion = buscar(actuacionId);
        InterpretacionId id = new InterpretacionId(actuacionId, composicionId);
        if (!interpretaciones.existsById(id)) {
            throw new ActuacionException("La composición no está en esa actuación");
        }
        if (actuacion.getEstado() == EstadoActuacion.REALIZADA
                && interpretaciones(actuacionId).size() == 1) {
            throw new ActuacionException(
                    "Es la única composición de una actuación ya realizada");
        }
        interpretaciones.deleteById(id);
    }

    private Actuacion buscar(Long id) {
        return actuaciones.findById(id)
                .orElseThrow(() -> new ActuacionException("La actuación no existe"));
    }

    private void comprobarOrden(Long sesionId, Long actuacionId, Integer orden) {
        if (orden == null || orden < 1) {
            throw new ActuacionException("El orden debe ser mayor que cero");
        }
        if (listar(sesionId).stream().anyMatch(a -> a.getOrden() == orden
                && !Objects.equals(a.getId(), actuacionId))) {
            throw new ActuacionException("Ese orden ya está ocupado en la sesión");
        }
    }
}
