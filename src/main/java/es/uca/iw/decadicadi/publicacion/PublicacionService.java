package es.uca.iw.decadicadi.publicacion;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionRepository;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.fase.FaseRepository;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class PublicacionService {

    private final PublicacionRepository publicaciones;
    private final VersionPublicacionRepository versiones;
    private final EdicionRepository ediciones;
    private final FaseRepository fases;
    private final UsuarioRepository usuarios;

    public PublicacionService(PublicacionRepository publicaciones,
            VersionPublicacionRepository versiones, EdicionRepository ediciones,
            FaseRepository fases, UsuarioRepository usuarios) {
        this.publicaciones = publicaciones;
        this.versiones = versiones;
        this.ediciones = ediciones;
        this.fases = fases;
        this.usuarios = usuarios;
    }

    public List<Publicacion> listar() {
        return publicaciones.findAllByOrderByFechaCreacionDesc();
    }

    public List<Edicion> listarEdiciones() {
        return ediciones.findAllByOrderByAnioDesc();
    }

    public List<Fase> listarFases(Integer anio) {
        return fases.findByEdicionAnioOrderByOrdenAsc(anio);
    }

    public List<VersionPublicacion> historial(Long publicacionId) {
        return versiones.findByPublicacionIdOrderByNumeroDesc(publicacionId);
    }

    // Consulta pública: la última versión aprobada de cada publicación no archivada
    @PreAuthorize("permitAll()")
    public List<VersionPublicacion> listarOficiales() {
        return versiones.findByEstadoOrderByFechaAprobacionDesc(EstadoVersion.APROBADA).stream()
                .filter(v -> v.getPublicacion().getEstado() != EstadoPublicacion.ARCHIVADA)
                .collect(Collectors.toMap(v -> v.getPublicacion().getId(), v -> v,
                        BinaryOperator.maxBy(
                                Comparator.comparingInt(VersionPublicacion::getNumero))))
                .values().stream()
                .sorted(Comparator.comparing(VersionPublicacion::getFechaAprobacion).reversed())
                .toList();
    }

    @Transactional
    public Publicacion crear(Integer anio, Long faseId, String titulo, TipoPublicacion tipo,
            String contenido) {
        if (anio == null || tipo == null) {
            throw new PublicacionException("Indica la edición y el tipo");
        }
        if (titulo == null || titulo.isBlank() || titulo.strip().length() > 200) {
            throw new PublicacionException("El título es obligatorio y admite 200 caracteres");
        }
        String texto = exigirContenido(contenido);
        Edicion edicion = ediciones.findById(anio)
                .orElseThrow(() -> new PublicacionException("La edición no existe"));
        Fase fase = faseId == null ? null : fases.findById(faseId)
                .filter(f -> Objects.equals(f.getEdicion().getAnio(), anio))
                .orElseThrow(() -> new PublicacionException(
                        "La fase no pertenece a la edición"));
        Usuario autor = usuarioActual();
        Publicacion publicacion = publicaciones.save(
                new Publicacion(edicion, fase, titulo.strip(), tipo, autor));
        versiones.save(new VersionPublicacion(publicacion, 1, texto, autor));
        return publicacion;
    }

    // Modificar el contenido crea una versión nueva; las anteriores se conservan
    @Transactional
    public VersionPublicacion modificar(Long publicacionId, String contenido) {
        String texto = exigirContenido(contenido);
        Publicacion publicacion = buscarEditable(publicacionId);
        int siguiente = historial(publicacionId).get(0).getNumero() + 1;
        publicacion.cambiarEstado(EstadoPublicacion.PENDIENTE_APROBACION);
        return versiones.save(
                new VersionPublicacion(publicacion, siguiente, texto, usuarioActual()));
    }

    // Se aprueba la última versión; puede hacerlo su propio creador
    @Transactional
    public void aprobar(Long publicacionId) {
        Publicacion publicacion = buscarEditable(publicacionId);
        VersionPublicacion ultima = historial(publicacionId).get(0);
        if (ultima.getEstado() == EstadoVersion.APROBADA) {
            throw new PublicacionException("La última versión ya está aprobada");
        }
        ultima.aprobar(usuarioActual());
        publicacion.cambiarEstado(EstadoPublicacion.PUBLICADA);
    }

    @Transactional
    public void archivar(Long publicacionId) {
        buscarEditable(publicacionId).cambiarEstado(EstadoPublicacion.ARCHIVADA);
    }

    private Publicacion buscarEditable(Long id) {
        Publicacion publicacion = publicaciones.findById(id)
                .orElseThrow(() -> new PublicacionException("La publicación no existe"));
        if (publicacion.getEstado() == EstadoPublicacion.ARCHIVADA) {
            throw new PublicacionException("La publicación está archivada");
        }
        return publicacion;
    }

    private Usuario usuarioActual() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new PublicacionException("El usuario actual no existe"));
    }

    private static String exigirContenido(String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new PublicacionException("El contenido es obligatorio");
        }
        return contenido.strip();
    }
}
