package es.uca.iw.decadicadi.sancion;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.entidad.EstadoAutorizacion;
import es.uca.iw.decadicadi.entidad.UsuarioEntidadRepository;
import es.uca.iw.decadicadi.usuario.NombreRol;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

// Privado: solo lo ven el reclamante y la administración
@Service
@Transactional(readOnly = true)
public class ReclamacionService {

    private static final String ADMIN = "hasRole('ADMINISTRADOR')";
    private static final String REPRESENTANTE = "hasRole('REPRESENTANTE')";
    private static final String AMBOS = "hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE')";
    private static final int MAXIMO_TEXTO = 5_000;

    private final ReclamacionRepository reclamaciones;
    private final HistorialReclamacionRepository historial;
    private final SancionRepository sanciones;
    private final UsuarioRepository usuarios;
    private final UsuarioEntidadRepository autorizaciones;

    public ReclamacionService(ReclamacionRepository reclamaciones,
            HistorialReclamacionRepository historial, SancionRepository sanciones,
            UsuarioRepository usuarios, UsuarioEntidadRepository autorizaciones) {
        this.reclamaciones = reclamaciones;
        this.historial = historial;
        this.sanciones = sanciones;
        this.usuarios = usuarios;
        this.autorizaciones = autorizaciones;
    }

    @PreAuthorize(ADMIN)
    public List<Reclamacion> listar() {
        return reclamaciones.findAllByOrderByFechaPresentacionDesc();
    }

    @PreAuthorize(REPRESENTANTE)
    public List<Reclamacion> mias() {
        return reclamaciones
                .findByReclamanteIdOrderByFechaPresentacionDesc(actual().getId());
    }

    // Sanciones firmes que todavía no tienen reclamación
    @PreAuthorize(REPRESENTANTE)
    public List<Sancion> reclamables() {
        if (!autorizado(actual())) {
            return List.of();
        }
        return sanciones.findByEstadoOrderByFechaImposicionDesc(EstadoSancion.FIRME).stream()
                .filter(s -> !reclamaciones.existsBySancionId(s.getId()))
                .toList();
    }

    @Transactional
    @PreAuthorize(REPRESENTANTE)
    public Reclamacion presentar(Long sancionId, String motivo) {
        Usuario usuario = actual();
        // El registro es público: se exige una autorización dada por el administrador
        if (!autorizado(usuario)) {
            throw new SancionException("Necesitas una autorización activa en una entidad");
        }
        if (sancionId == null) {
            throw new SancionException("Selecciona una sanción");
        }
        String texto = texto(motivo, "El motivo");
        Sancion sancion = sanciones.findById(sancionId)
                .filter(s -> s.getEstado() == EstadoSancion.FIRME)
                .orElseThrow(() -> new SancionException("Esa sanción no se puede reclamar"));
        if (reclamaciones.existsBySancionId(sancionId)) {
            throw new SancionException("Esa sanción ya tiene una reclamación");
        }
        Reclamacion reclamacion = reclamaciones.save(
                new Reclamacion(sancion, usuario, texto));
        anotar(reclamacion, usuario, "PRESENTACION", null, texto);
        return reclamacion;
    }

    // Comunicaciones del reclamante o de la administración mientras siga abierta
    @Transactional
    @PreAuthorize(AMBOS)
    public void comunicar(Long id, String mensaje) {
        Usuario usuario = actual();
        Reclamacion reclamacion = abierta(visible(id, usuario));
        anotar(reclamacion, usuario, "COMUNICACION", reclamacion.getEstado(),
                texto(mensaje, "El mensaje"));
    }

    @Transactional
    @PreAuthorize(ADMIN)
    public void revisar(Long id) {
        Usuario usuario = actual();
        Reclamacion reclamacion = abierta(visible(id, usuario));
        if (reclamacion.getEstado() != EstadoReclamacion.PENDIENTE) {
            throw new SancionException("La reclamación ya está en revisión");
        }
        reclamacion.revisar();
        anotar(reclamacion, usuario, "CAMBIO_ESTADO", EstadoReclamacion.PENDIENTE, null);
    }

    // No cambia la sanción: si se acepta, el administrador decide si la anula
    @Transactional
    @PreAuthorize(ADMIN)
    public void resolver(Long id, boolean aceptar, String resolucion) {
        Usuario usuario = actual();
        Reclamacion reclamacion = abierta(visible(id, usuario));
        String texto = texto(resolucion, "La resolución");
        EstadoReclamacion anterior = reclamacion.getEstado();
        reclamacion.resolver(aceptar ? EstadoReclamacion.ACEPTADA : EstadoReclamacion.RECHAZADA,
                texto, usuario);
        anotar(reclamacion, usuario, "RESOLUCION", anterior, texto);
    }

    @PreAuthorize(AMBOS)
    public List<HistorialReclamacion> historial(Long id) {
        visible(id, actual());
        return historial.findByReclamacionIdOrderByIdAsc(id);
    }

    private Reclamacion visible(Long id, Usuario usuario) {
        Reclamacion reclamacion = reclamaciones.findById(id)
                .orElseThrow(() -> new SancionException("La reclamación no existe"));
        boolean admin = usuario.getRoles().stream()
                .anyMatch(r -> r.getNombre() == NombreRol.ADMINISTRADOR);
        if (!admin && !reclamacion.getReclamante().getId().equals(usuario.getId())) {
            throw new AccessDeniedException("La reclamación es privada");
        }
        return reclamacion;
    }

    private static Reclamacion abierta(Reclamacion reclamacion) {
        if (reclamacion.getEstado().resuelta()) {
            throw new SancionException("La reclamación ya está resuelta");
        }
        return reclamacion;
    }

    private boolean autorizado(Usuario usuario) {
        return autorizaciones.tieneAutorizacion(usuario.getId(), EstadoAutorizacion.ACTIVA,
                LocalDate.now());
    }

    private void anotar(Reclamacion reclamacion, Usuario usuario, String accion,
            EstadoReclamacion anterior, String observaciones) {
        historial.save(new HistorialReclamacion(reclamacion, usuario, accion, anterior,
                observaciones));
    }

    private Usuario actual() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new SancionException("El usuario actual no existe"));
    }

    private static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank() || valor.strip().length() > MAXIMO_TEXTO) {
            throw new SancionException(
                    campo + " es obligatorio (máximo " + MAXIMO_TEXTO + " caracteres)");
        }
        return valor.strip();
    }
}
