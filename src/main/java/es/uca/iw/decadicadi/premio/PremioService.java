package es.uca.iw.decadicadi.premio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.entidad.Entidad;
import es.uca.iw.decadicadi.entidad.EntidadRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class PremioService {

    private static final BigDecimal IMPORTE_MAXIMO = new BigDecimal("99999999.99");

    private final PremioRepository premios;
    private final AgrupacionRepository agrupaciones;
    private final EntidadRepository entidades;

    public PremioService(PremioRepository premios, AgrupacionRepository agrupaciones,
            EntidadRepository entidades) {
        this.premios = premios;
        this.agrupaciones = agrupaciones;
        this.entidades = entidades;
    }

    // agrupacionId == null devuelve todos
    public List<Premio> listar(Long agrupacionId) {
        return agrupacionId == null ? premios.findAllByOrderByFechaConcesionDesc()
                : premios.findByAgrupacionIdOrderByFechaConcesionDesc(agrupacionId);
    }

    // Consulta pública: se puede ver sin iniciar sesión
    @PreAuthorize("permitAll()")
    public List<Premio> listarPublicos() {
        return premios.findAllByOrderByFechaConcesionDesc();
    }

    public List<Agrupacion> listarAgrupaciones() {
        return agrupaciones.findAll();
    }

    public List<Entidad> listarEntidades() {
        return entidades.findAllByOrderByNombreAsc();
    }

    // id == null significa alta
    @Transactional
    public Premio guardar(Long id, Long agrupacionId, Long entidadId, String nombre,
            String descripcion, String tipo, LocalDate fecha, BigDecimal importe) {
        if (agrupacionId == null || fecha == null) {
            throw new PremioException("Indica la agrupación y la fecha de concesión");
        }
        String nombreLimpio = texto(nombre, 150, "El nombre");
        String tipoLimpio = texto(tipo, 50, "El tipo");
        if (nombreLimpio == null || tipoLimpio == null) {
            throw new PremioException("El nombre y el tipo son obligatorios");
        }
        String descripcionLimpia = texto(descripcion, 255, "La descripción");
        if (importe != null && (importe.signum() < 0 || importe.compareTo(IMPORTE_MAXIMO) > 0
                || importe.stripTrailingZeros().scale() > 2)) {
            throw new PremioException(
                    "El importe debe estar entre 0 y 99999999,99, con dos decimales como mucho");
        }
        Agrupacion agrupacion = agrupaciones.findById(agrupacionId)
                .orElseThrow(() -> new PremioException("La agrupación no existe"));
        Entidad entidad = entidadId == null ? null : entidades.findById(entidadId)
                .orElseThrow(() -> new PremioException("La entidad no existe"));
        Premio premio = id == null ? Premio.nuevo() : premios.findById(id)
                .orElseThrow(() -> new PremioException("El premio no existe"));
        premio.cambiarDatos(agrupacion, entidad, nombreLimpio, descripcionLimpia, tipoLimpio,
                fecha, importe);
        return premios.save(premio);
    }

    private static String texto(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        if (valor.strip().length() > maximo) {
            throw new PremioException(campo + " admite como máximo " + maximo + " caracteres");
        }
        return valor.strip();
    }
}
