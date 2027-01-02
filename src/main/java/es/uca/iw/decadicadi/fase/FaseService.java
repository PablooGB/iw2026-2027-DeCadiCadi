
package es.uca.iw.decadicadi.fase;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionRepository;

@Service
@Transactional(readOnly = true)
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

    // Consultas: administrador y jurado
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<Fase> listarFases(Integer anio) {
        return fases.findByEdicionAnioOrderByOrdenAsc(anio);
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<Sesion> listarSesiones(Long faseId) {
        return sesiones.findByFaseIdOrderByFechaAscHoraInicioAsc(faseId);
    }

    // Gestión: solo administrador
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public Fase guardarFase(Long id, Integer anio, String nombre, Integer orden,
            LocalDate inicio, LocalDate fin) {
        Fase fase = id == null ? new Fase(buscarEdicion(anio)) : buscarFase(id);
        String limpio = texto(nombre, 50, "El nombre");
        if (orden == null || orden < 1) {
            throw new FaseException("El orden debe ser mayor que cero");
        }
        if (inicio != null && fin != null && fin.isBefore(inicio)) {
            throw new FaseException("La fecha de fin no puede ser anterior a la de inicio");
        }
        for (Fase otra : listarFases(fase.getEdicion().getAnio())) {
            if (!Objects.equals(otra.getId(), id)
                    && (otra.getNombre().equalsIgnoreCase(limpio) || otra.getOrden() == orden)) {
                throw new FaseException("Ya hay una fase con ese nombre u orden");
            }
        }
        if (id != null && listarSesiones(id).stream()
                .anyMatch(s -> fuera(s.getFecha(), inicio, fin))) {
            throw new FaseException("Hay sesiones que quedarían fuera de esas fechas");
        }
        fase.cambiarDatos(limpio, orden, inicio, fin);
        return fases.save(fase);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public Sesion guardarSesion(Long id, Long faseId, String nombre, LocalDate fecha,
            LocalTime inicio, LocalTime fin, String lugar) {
        Sesion sesion = id == null ? new Sesion(buscarFase(faseId))
                : sesiones.findById(id)
                        .orElseThrow(() -> new FaseException("La sesión no existe"));
        Fase fase = sesion.getFase();
        String limpio = texto(nombre, 100, "El nombre");
        if (fecha == null || inicio == null || fin == null || inicio.equals(fin)) {
            throw new FaseException("Indica fecha, hora de inicio y una hora de fin distinta");
        }
        if (fuera(fecha, fase.getFechaInicio(), fase.getFechaFin())) {
            throw new FaseException("La fecha está fuera del periodo de la fase");
        }
        String sitio = lugar == null || lugar.isBlank() ? null : texto(lugar, 150, "El lugar");
        boolean repetida = listarSesiones(fase.getId()).stream()
                .anyMatch(s -> !Objects.equals(s.getId(), id)
                        && s.getNombre().equalsIgnoreCase(limpio));
        if (repetida) {
            throw new FaseException("Ya hay una sesión con ese nombre en la fase");
        }
        sesion.planificar(limpio, fecha, inicio, fin, sitio);
        return sesiones.save(sesion);
    }

    private static boolean fuera(LocalDate fecha, LocalDate inicio, LocalDate fin) {
        return (inicio != null && fecha.isBefore(inicio)) || (fin != null && fecha.isAfter(fin));
    }

    private static String texto(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank() || valor.strip().length() > maximo) {
            throw new FaseException(campo + " es obligatorio (máximo " + maximo + " caracteres)");
        }
        return valor.strip();
    }

    private Edicion buscarEdicion(Integer anio) {
        if (anio == null) {
            throw new FaseException("Selecciona una edición");
        }
        return ediciones.findById(anio)
                .orElseThrow(() -> new FaseException("La edición no existe"));
    }

    private Fase buscarFase(Long id) {
        if (id == null) {
            throw new FaseException("Selecciona una fase");
        }
        return fases.findById(id)
                .orElseThrow(() -> new FaseException("La fase no existe"));
    }
}
