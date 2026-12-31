package es.uca.iw.decadicadi.inscripcion;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionRepository;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.entidad.Entidad;
import es.uca.iw.decadicadi.entidad.EstadoAutorizacion;
import es.uca.iw.decadicadi.entidad.UsuarioEntidadRepository;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.usuario.NombreRol;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class InscripcionService {

    private static final String ADMIN = "hasRole('ADMINISTRADOR')";
    private static final String REPRESENTANTE = "hasRole('REPRESENTANTE')";
    private static final String AMBOS = "hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE')";

    private final InscripcionRepository inscripciones;
    private final HistorialInscripcionRepository historial;
    private final AgrupacionRepository agrupaciones;
    private final EdicionRepository ediciones;
    private final UsuarioEntidadRepository autorizaciones;
    private final UsuarioRepository usuarios;

    public InscripcionService(InscripcionRepository inscripciones,
            HistorialInscripcionRepository historial, AgrupacionRepository agrupaciones,
            EdicionRepository ediciones, UsuarioEntidadRepository autorizaciones,
            UsuarioRepository usuarios) {
        this.inscripciones = inscripciones;
        this.historial = historial;
        this.agrupaciones = agrupaciones;
        this.ediciones = ediciones;
        this.autorizaciones = autorizaciones;
        this.usuarios = usuarios;
    }

    @PreAuthorize(ADMIN)
    public List<Inscripcion> listar() {
        return inscripciones.findAllByOrderByFechaInscripcionDesc();
    }

    // Las de todas las entidades en las que tengo autorización vigente
    @PreAuthorize(REPRESENTANTE)
    public List<Inscripcion> mias() {
        List<Long> ids = entidades(actual()).stream().map(Entidad::getId).toList();
        return inscripciones.findByEntidadIdInOrderByFechaInscripcionDesc(ids);
    }

    @PreAuthorize(REPRESENTANTE)
    public List<Entidad> misEntidades() {
        return entidades(actual());
    }

    @PreAuthorize(REPRESENTANTE)
    public List<Integer> edicionesAbiertas() {
        return ediciones.findAllByOrderByAnioDesc().stream()
                .filter(e -> e.getEstado() == EstadoEdicion.INSCRIPCION_ABIERTA)
                .map(Edicion::getAnio)
                .toList();
    }

    // Registra la agrupación y presenta su inscripción
    @Transactional
    @PreAuthorize(REPRESENTANTE)
    public Inscripcion presentar(Long entidadId, Integer anio, String nombre,
            Modalidad modalidad) {
        Usuario usuario = actual();
        Entidad entidad = entidades(usuario).stream()
                .filter(e -> e.getId().equals(entidadId))
                .findFirst()
                .orElseThrow(() -> new InscripcionException(
                        "Selecciona una entidad en la que tengas autorización"));
        Edicion edicion = (anio == null ? null : ediciones.findById(anio).orElse(null));
        if (edicion == null || edicion.getEstado() != EstadoEdicion.INSCRIPCION_ABIERTA) {
            throw new InscripcionException("La edición no tiene la inscripción abierta");
        }
        String limpio = validar(nombre, modalidad);
        comprobarNombre(anio, limpio);
        Agrupacion agrupacion = agrupaciones.save(new Agrupacion(edicion, limpio, modalidad));
        Inscripcion inscripcion = inscripciones.save(new Inscripcion(agrupacion, entidad));
        anotar(inscripcion, usuario, "PRESENTACION", null, datos(agrupacion));
        return inscripcion;
    }

    // Solo si el administrador ha habilitado la corrección; vuelve a quedar pendiente
    @Transactional
    @PreAuthorize(REPRESENTANTE)
    public void corregir(Long id, String nombre, Modalidad modalidad) {
        Usuario usuario = actual();
        Inscripcion inscripcion = visible(id, usuario);
        if (inscripcion.getEstado() != EstadoInscripcion.EN_CORRECCION) {
            throw new InscripcionException("La inscripción no se puede modificar");
        }
        Agrupacion agrupacion = inscripcion.getAgrupacion();
        String limpio = validar(nombre, modalidad);
        if (!agrupacion.getNombre().equalsIgnoreCase(limpio)) {
            comprobarNombre(agrupacion.getEdicion().getAnio(), limpio);
        }
        String antes = datos(agrupacion);
        agrupacion.cambiarDatos(limpio, modalidad);
        inscripcion.cambiarEstado(EstadoInscripcion.PENDIENTE, null);
        anotar(inscripcion, usuario, "CORRECCION", antes, datos(agrupacion));
    }

    @Transactional
    @PreAuthorize(ADMIN)
    public void validar(Long id) {
        resolver(id, EstadoInscripcion.VALIDADA, null);
    }

    @Transactional
    @PreAuthorize(ADMIN)
    public void rechazar(Long id, String motivo) {
        if (motivo == null || motivo.isBlank() || motivo.strip().length() > 5_000) {
            throw new InscripcionException("Indica el motivo del rechazo");
        }
        resolver(id, EstadoInscripcion.RECHAZADA, motivo.strip());
    }

    @Transactional
    @PreAuthorize(ADMIN)
    public void habilitarCorreccion(Long id) {
        Usuario usuario = actual();
        Inscripcion inscripcion = visible(id, usuario);
        EstadoInscripcion antes = inscripcion.getEstado();
        if (antes == EstadoInscripcion.EN_CORRECCION) {
            throw new InscripcionException("La corrección ya está habilitada");
        }
        inscripcion.cambiarEstado(EstadoInscripcion.EN_CORRECCION,
                inscripcion.getMotivoRechazo());
        anotar(inscripcion, usuario, "HABILITAR_CORRECCION", antes.texto(),
                inscripcion.getEstado().texto());
    }

    @PreAuthorize(AMBOS)
    public List<HistorialInscripcion> historial(Long id) {
        visible(id, actual());
        return historial.findByInscripcionIdOrderByIdAsc(id);
    }

    private void resolver(Long id, EstadoInscripcion nuevo, String motivo) {
        Usuario usuario = actual();
        Inscripcion inscripcion = visible(id, usuario);
        if (inscripcion.getEstado() != EstadoInscripcion.PENDIENTE) {
            throw new InscripcionException("Solo se resuelven inscripciones pendientes");
        }
        inscripcion.cambiarEstado(nuevo, motivo);
        anotar(inscripcion, usuario, nuevo.name(), EstadoInscripcion.PENDIENTE.texto(),
                motivo == null ? nuevo.texto() : nuevo.texto() + ": " + motivo);
    }

    private Inscripcion visible(Long id, Usuario usuario) {
        Inscripcion inscripcion = inscripciones.findById(id)
                .orElseThrow(() -> new InscripcionException("La inscripción no existe"));
        boolean admin = usuario.getRoles().stream()
                .anyMatch(r -> r.getNombre() == NombreRol.ADMINISTRADOR);
        if (!admin && entidades(usuario).stream()
                .noneMatch(e -> e.getId().equals(inscripcion.getEntidad().getId()))) {
            throw new AccessDeniedException("La inscripción es de otra entidad");
        }
        return inscripcion;
    }

    private List<Entidad> entidades(Usuario usuario) {
        return autorizaciones.entidadesAutorizadas(usuario.getId(), EstadoAutorizacion.ACTIVA,
                LocalDate.now());
    }

    private void comprobarNombre(Integer anio, String nombre) {
        if (agrupaciones.existsByEdicionAnioAndNombreIgnoreCase(anio, nombre)) {
            throw new InscripcionException(
                    "Ya existe una agrupación con ese nombre en esta edición");
        }
    }

    private static String validar(String nombre, Modalidad modalidad) {
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 150
                || modalidad == null) {
            throw new InscripcionException(
                    "Indica la modalidad y un nombre de 150 caracteres como máximo");
        }
        return nombre.strip();
    }

    private static String datos(Agrupacion a) {
        return a.getNombre() + " (" + a.getModalidad().texto() + ")";
    }

    private void anotar(Inscripcion inscripcion, Usuario usuario, String accion,
            String antes, String despues) {
        historial.save(new HistorialInscripcion(inscripcion, usuario, accion, antes, despues));
    }

    private Usuario actual() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new InscripcionException("El usuario actual no existe"));
    }
}
