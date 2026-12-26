package es.uca.iw.decadicadi.clasificacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.fase.FaseRepository;
import es.uca.iw.decadicadi.modalidad.TipoValor;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ParametroService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final BigDecimal MAXIMO = new BigDecimal("99999999.99");

    private final ParametroRepository parametros;
    private final FaseRepository fases;

    public ParametroService(ParametroRepository parametros, FaseRepository fases) {
        this.parametros = parametros;
        this.fases = fases;
    }

    public List<ParametroClasificacion> listar(Long faseId) {
        return parametros.findByFaseIdOrderByNombreAsc(faseId);
    }

    // id == null significa alta; la fase de un parámetro no cambia
    @Transactional
    public ParametroClasificacion guardar(Long id, Long faseId, String nombre,
            String descripcion, BigDecimal valor, TipoValor tipo) {
        ParametroClasificacion parametro = id == null
                ? new ParametroClasificacion(fases.findById(faseId)
                        .orElseThrow(() -> new ParametroException("La fase no existe")))
                : parametros.findById(id)
                        .orElseThrow(() -> new ParametroException("El parámetro no existe"));
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 100
                || (descripcion != null && descripcion.strip().length() > 255)) {
            throw new ParametroException("El nombre es obligatorio; revisa las longitudes");
        }
        validar(valor, tipo);
        String limpio = nombre.strip();
        boolean repetido = listar(parametro.getFase().getId()).stream()
                .anyMatch(p -> !Objects.equals(p.getId(), id)
                        && p.getNombre().equalsIgnoreCase(limpio));
        if (repetido) {
            throw new ParametroException("La fase ya tiene un parámetro con ese nombre");
        }
        parametro.configurar(limpio,
                descripcion == null || descripcion.isBlank() ? null : descripcion.strip(),
                valor, tipo);
        return parametros.save(parametro);
    }

    private static void validar(BigDecimal valor, TipoValor tipo) {
        if (valor == null || tipo == null || tipo == TipoValor.TEXTO) {
            throw new ParametroException("Indica un valor y un tipo numérico o booleano");
        }
        if (valor.abs().compareTo(MAXIMO) > 0 || valor.stripTrailingZeros().scale() > 2) {
            throw new ParametroException("El valor admite como mucho dos decimales");
        }
        if (tipo == TipoValor.PORCENTAJE
                && (valor.signum() < 0 || valor.compareTo(CIEN) > 0)) {
            throw new ParametroException("El porcentaje debe estar entre 0 y 100");
        }
        if (tipo == TipoValor.BOOLEANO
                && valor.compareTo(BigDecimal.ZERO) != 0
                && valor.compareTo(BigDecimal.ONE) != 0) {
            throw new ParametroException("Un booleano solo admite 0 (no) o 1 (sí)");
        }
    }
}
