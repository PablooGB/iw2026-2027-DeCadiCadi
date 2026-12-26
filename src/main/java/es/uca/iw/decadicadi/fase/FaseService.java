package es.uca.iw.decadicadi.fase;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class FaseService {

    private final FaseRepository fases;
    private final SesionRepository sesiones;
    private final EdicionRepository ediciones;

    public FaseService(FaseRepository fases, SesionRepository sesiones,
            EdicionRepository ediciones) {
        this.fases = fases;
        this.sesiones = sesiones;
        this.ediciones = ediciones;
    }

    public List<Fase> listarFases(Integer anio) {
        return fases.findByEdicionAnio(anio).stream()
                .sorted(Comparator.comparing(Fase::getTipo))
                .toList();
    }

    public List<Sesion> listarSesiones(UUID faseId) {
        return sesiones.findByFaseIdOrderByInicioAsc(faseId);
    }

    @Transactional
    public Fase crearFase(Integer anio, TipoFase tipo) {
        if (anio == null) {
            throw new FaseException("Selecciona una edición");
        }
        Edicion edicion = ediciones.findById(anio)
                .orElseThrow(() -> new FaseException("La edición no existe"));
        comprobarTipo(anio, tipo);
        return fases.save(new Fase(edicion, tipo));
    }

    @Transactional
    public void cambiarTipo(UUID faseId, TipoFase tipo) {
        Fase fase = buscarFase(faseId);
        if (fase.getTipo() != tipo) {
            comprobarTipo(fase.getEdicion().getAnio(), tipo);
            fase.cambiarTipo(tipo);
        }
    }

    @Transactional
    public Sesion crearSesion(UUID faseId, LocalDateTime inicio, String lugar) {
        Fase fase = buscarFase(faseId);
        validarSesion(faseId, null, inicio, lugar);
        return sesiones.save(new Sesion(fase, inicio, lugar.strip()));
    }

    @Transactional
    public void actualizarSesion(UUID id, LocalDateTime inicio, String lugar) {
        Sesion sesion = sesiones.findById(id)
                .orElseThrow(() -> new FaseException("La sesión no existe"));
        validarSesion(sesion.getFase().getId(), id, inicio, lugar);
        sesion.planificar(inicio, lugar.strip());
    }

    private Fase buscarFase(UUID id) {
        if (id == null) {
            throw new FaseException("Selecciona una fase");
        }
        return fases.findById(id)
                .orElseThrow(() -> new FaseException("La fase no existe"));
    }

    private void comprobarTipo(Integer anio, TipoFase tipo) {
        if (tipo == null) {
            throw new FaseException("Selecciona el tipo de fase");
        }
        if (fases.existsByEdicionAnioAndTipo(anio, tipo)) {
            throw new FaseException("La edición ya tiene esa fase");
        }
    }

    private void validarSesion(UUID faseId, UUID sesionId, LocalDateTime inicio, String lugar) {
        if (inicio == null) {
            throw new FaseException("Indica la fecha y la hora");
        }
        if (lugar == null || lugar.isBlank() || lugar.strip().length() > 100) {
            throw new FaseException("El lugar es obligatorio (máximo 100 caracteres)");
        }
        sesiones.findByFaseIdAndInicio(faseId, inicio)
                .filter(otra -> !otra.getId().equals(sesionId))
                .ifPresent(otra -> {
                    throw new FaseException("Ya hay una sesión de esta fase a esa hora");
                });
    }
}
