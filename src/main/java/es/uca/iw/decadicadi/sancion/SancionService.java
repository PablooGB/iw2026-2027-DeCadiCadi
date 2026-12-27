package es.uca.iw.decadicadi.sancion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class SancionService {

    private static final BigDecimal PUNTOS_MAXIMOS = new BigDecimal("999999.99");

    private final SancionRepository sanciones;
    private final AgrupacionRepository agrupaciones;
    private final UsuarioRepository usuarios;

    public SancionService(SancionRepository sanciones, AgrupacionRepository agrupaciones,
            UsuarioRepository usuarios) {
        this.sanciones = sanciones;
        this.agrupaciones = agrupaciones;
        this.usuarios = usuarios;
    }

    public List<Sancion> listar() {
        return sanciones.findAllByOrderByFechaImposicionDesc();
    }

    // Consulta pública: solo las sanciones firmes
    @PreAuthorize("permitAll()")
    public List<Sancion> listarOficiales() {
        return sanciones.findByEstadoOrderByFechaImposicionDesc(EstadoSancion.FIRME);
    }

    public List<Agrupacion> listarAgrupaciones() {
        return agrupaciones.findAll();
    }

    // id == null significa alta; el responsable es quien la registra
    @Transactional
    public Sancion guardar(Long id, Long agrupacionId, String tipo, String descripcion,
            BigDecimal puntos, LocalDateTime fecha, EstadoSancion estado) {
        if (agrupacionId == null || fecha == null || estado == null) {
            throw new SancionException("Indica la agrupación, la fecha y el estado");
        }
        if (tipo == null || tipo.isBlank() || tipo.strip().length() > 50) {
            throw new SancionException("El tipo es obligatorio y admite 50 caracteres");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new SancionException("El motivo es obligatorio");
        }
        if (puntos != null && (puntos.signum() < 0 || puntos.compareTo(PUNTOS_MAXIMOS) > 0
                || puntos.stripTrailingZeros().scale() > 2)) {
            throw new SancionException(
                    "Los puntos no pueden ser negativos y admiten dos decimales");
        }
        Agrupacion agrupacion = agrupaciones.findById(agrupacionId)
                .orElseThrow(() -> new SancionException("La agrupación no existe"));
        Sancion sancion = id == null ? nueva() : sanciones.findById(id)
                .orElseThrow(() -> new SancionException("La sanción no existe"));
        sancion.cambiarDatos(agrupacion, tipo.strip(), descripcion.strip(), puntos, fecha,
                estado);
        return sanciones.save(sancion);
    }

    private Sancion nueva() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return new Sancion(usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new SancionException("El usuario actual no existe")));
    }
}
