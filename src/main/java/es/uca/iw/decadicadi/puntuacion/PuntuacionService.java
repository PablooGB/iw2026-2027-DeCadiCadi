package es.uca.iw.decadicadi.puntuacion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.actuacion.Actuacion;
import es.uca.iw.decadicadi.actuacion.ActuacionRepository;
import es.uca.iw.decadicadi.actuacion.EstadoActuacion;
import es.uca.iw.decadicadi.jurado.Cargo;
import es.uca.iw.decadicadi.jurado.EstadoJurado;
import es.uca.iw.decadicadi.jurado.MiembroJurado;
import es.uca.iw.decadicadi.jurado.MiembroJuradoRepository;

// El vocal es la persona del jurado con el mismo correo que la cuenta
@Service
@Transactional(readOnly = true)
public class PuntuacionService {

    private final PuntuacionRepository puntuaciones;
    private final DetalleRepository detalles;
    private final CambioRepository cambios;
    private final CriterioRepository criterios;
    private final ActuacionRepository actuaciones;
    private final MiembroJuradoRepository miembros;

    public PuntuacionService(PuntuacionRepository puntuaciones, DetalleRepository detalles,
            CambioRepository cambios, CriterioRepository criterios,
            ActuacionRepository actuaciones, MiembroJuradoRepository miembros) {
        this.puntuaciones = puntuaciones;
        this.detalles = detalles;
        this.cambios = cambios;
        this.criterios = criterios;
        this.actuaciones = actuaciones;
        this.miembros = miembros;
    }

    @PreAuthorize("hasRole('JURADO')")
    public List<Actuacion> misActuaciones() {
        return actuaciones.findAll().stream()
                .filter(a -> a.getEstado() != EstadoActuacion.CANCELADA)
                .filter(a -> vocal(a).isPresent())
                .toList();
    }

    @PreAuthorize("hasRole('JURADO')")
    public List<CriterioPuntuacion> criteriosDe(Long actuacionId) {
        return criteriosDe(buscarActuacion(actuacionId));
    }

    @PreAuthorize("hasRole('JURADO')")
    public Optional<Puntuacion> miPuntuacion(Long actuacionId) {
        return vocal(buscarActuacion(actuacionId)).flatMap(
                m -> puntuaciones.findByActuacionIdAndMiembroId(actuacionId, m.getId()));
    }

    @PreAuthorize("hasRole('JURADO')")
    public List<DetallePuntuacion> misNotas(Long actuacionId) {
        return miPuntuacion(actuacionId)
                .map(p -> detalles.findByPuntuacionIdOrderByCriterioOrdenAsc(p.getId()))
                .orElse(List.of());
    }

    // Guarda un borrador o, con enviar, la puntuación definitiva
    @Transactional
    @PreAuthorize("hasRole('JURADO')")
    public void puntuar(Long actuacionId, Map<Long, BigDecimal> notas, boolean enviar) {
        Actuacion actuacion = buscarActuacion(actuacionId);
        MiembroJurado miembro = vocal(actuacion).orElseThrow(() -> new PuntuacionException(
                "Solo puntúan los vocales del jurado activo de esa edición"));
        if (actuacion.getEstado() == EstadoActuacion.CANCELADA) {
            throw new PuntuacionException("La actuación está cancelada");
        }
        Puntuacion puntuacion = puntuaciones
                .findByActuacionIdAndMiembroId(actuacionId, miembro.getId())
                .orElseGet(() -> new Puntuacion(miembro, actuacion));
        if (puntuacion.getEstado() != EstadoPuntuacion.BORRADOR) {
            throw new PuntuacionException("La puntuación enviada no se puede modificar");
        }
        List<CriterioPuntuacion> validos = criteriosDe(actuacion);
        List<Long> ids = validos.stream().map(CriterioPuntuacion::getId).toList();
        if (notas.isEmpty() || !ids.containsAll(notas.keySet())) {
            throw new PuntuacionException("Indica notas de criterios de esta modalidad");
        }
        if (enviar && !notas.keySet().containsAll(ids)) {
            throw new PuntuacionException("Para enviar hay que puntuar todos los criterios");
        }
        puntuacion.cambiarEstado(
                enviar ? EstadoPuntuacion.ENVIADA : EstadoPuntuacion.BORRADOR);
        Puntuacion guardada = puntuaciones.save(puntuacion);
        List<DetallePuntuacion> actuales =
                detalles.findByPuntuacionIdOrderByCriterioOrdenAsc(guardada.getId());
        for (CriterioPuntuacion criterio : validos) {
            BigDecimal nota = notas.get(criterio.getId());
            if (nota == null) {
                continue;
            }
            validar(nota, criterio);
            DetallePuntuacion detalle = actuales.stream()
                    .filter(d -> d.getCriterio().getId().equals(criterio.getId())).findFirst()
                    .orElseGet(() -> new DetallePuntuacion(guardada, criterio));
            detalle.anotar(nota);
            detalles.save(detalle);
        }
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<Puntuacion> listar(Long actuacionId) {
        return puntuaciones.findByActuacionIdOrderById(actuacionId);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<DetallePuntuacion> detalles(Long puntuacionId) {
        return detalles.findByPuntuacionIdOrderByCriterioOrdenAsc(puntuacionId);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<CambioPuntuacion> historial(Long puntuacionId) {
        return cambios.findByPuntuacionIdOrderByIdAsc(puntuacionId);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void rectificar(Long puntuacionId, Long criterioId, BigDecimal nota, String motivo) {
        Puntuacion puntuacion = puntuaciones.findById(puntuacionId)
                .orElseThrow(() -> new PuntuacionException("La puntuación no existe"));
        if (puntuacion.getEstado() == EstadoPuntuacion.BORRADOR) {
            throw new PuntuacionException("Solo se rectifican puntuaciones enviadas");
        }
        if (motivo == null || motivo.isBlank() || motivo.length() > 255) {
            throw new PuntuacionException("El motivo es obligatorio (máximo 255 caracteres)");
        }
        DetallePuntuacion detalle = detalles(puntuacionId).stream()
                .filter(d -> d.getCriterio().getId().equals(criterioId)).findFirst()
                .orElseThrow(() -> new PuntuacionException("Selecciona un criterio"));
        validar(nota, detalle.getCriterio());
        String usuario = SecurityContextHolder.getContext().getAuthentication().getName();
        cambios.save(new CambioPuntuacion(detalle, puntuacion, nota, usuario, motivo.strip()));
        detalle.anotar(nota);
        puntuacion.cambiarEstado(EstadoPuntuacion.RECTIFICADA);
    }

    private static void validar(BigDecimal nota, CriterioPuntuacion criterio) {
        if (nota == null || nota.signum() < 0 || nota.compareTo(criterio.getMaxima()) > 0
                || nota.stripTrailingZeros().scale() > 2) {
            throw new PuntuacionException(criterio.getNombre() + ": la nota va de 0 a "
                    + criterio.getMaxima() + " con dos decimales como mucho");
        }
    }

    private Actuacion buscarActuacion(Long id) {
        return actuaciones.findById(id)
                .orElseThrow(() -> new PuntuacionException("La actuación no existe"));
    }

    private List<CriterioPuntuacion> criteriosDe(Actuacion actuacion) {
        return criterios.findByEdicionAnioAndModalidadOrderByOrdenAsc(
                actuacion.getSesion().getFase().getEdicion().getAnio(),
                actuacion.getAgrupacion().getModalidad());
    }

    // Miembro vocal del usuario actual, vigente el día de la sesión
    private Optional<MiembroJurado> vocal(Actuacion actuacion) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer anio = actuacion.getSesion().getFase().getEdicion().getAnio();
        LocalDate dia = actuacion.getSesion().getFecha();
        return miembros.findByPersonaEmailIgnoreCase(email).stream()
                .filter(m -> m.getJurado().getEdicion().getAnio().equals(anio))
                .filter(m -> m.getJurado().getEstado() == EstadoJurado.ACTIVO)
                .filter(m -> m.getCargo() == Cargo.VOCAL_TITULAR
                        || m.getCargo() == Cargo.VOCAL_SUPLENTE)
                .filter(m -> !dia.isBefore(m.getFechaInicio())
                        && (m.getFechaFin() == null || !dia.isAfter(m.getFechaFin())))
                .findFirst();
    }
}
