package es.uca.iw.decadicadi.modalidad;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ReglaModalidadService {

    private final ReglaModalidadRepository reglas;
    private final EdicionRepository ediciones;

    public ReglaModalidadService(ReglaModalidadRepository reglas, EdicionRepository ediciones) {
        this.reglas = reglas;
        this.ediciones = ediciones;
    }

    public List<ReglaModalidad> listar(Integer anio) {
        return reglas.findByEdicionAnioOrderByModalidadAscNombreAsc(anio);
    }

    // id == null significa alta
    @Transactional
    public ReglaModalidad guardar(Long id, Integer anio, Modalidad modalidad, String nombre,
            String descripcion, String valor, TipoValor tipo) {
        if (anio == null || modalidad == null || tipo == null) {
            throw new ReglaException("Selecciona edición, modalidad y tipo de valor");
        }
        if (vacio(nombre) || nombre.strip().length() > 100
                || vacio(valor) || valor.strip().length() > 100
                || (descripcion != null && descripcion.strip().length() > 255)) {
            throw new ReglaException("Nombre y valor son obligatorios; revisa las longitudes");
        }
        String limpio = nombre.strip();
        String dato = valor.strip();
        validar(dato, tipo);
        boolean repetida = listar(anio).stream()
                .anyMatch(r -> !Objects.equals(r.getId(), id) && r.getModalidad() == modalidad
                        && r.getNombre().equalsIgnoreCase(limpio));
        if (repetida) {
            throw new ReglaException("Esa modalidad ya tiene una regla con ese nombre");
        }
        ReglaModalidad regla;
        if (id == null) {
            Edicion edicion = ediciones.findById(anio)
                    .orElseThrow(() -> new ReglaException("La edición no existe"));
            regla = new ReglaModalidad(edicion);
        } else {
            regla = reglas.findById(id)
                    .orElseThrow(() -> new ReglaException("La regla no existe"));
        }
        regla.configurar(modalidad, limpio,
                vacio(descripcion) ? null : descripcion.strip(), dato, tipo);
        return reglas.save(regla);
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private static void validar(String valor, TipoValor tipo) {
        boolean valido = switch (tipo) {
            case NUMERICO -> esNumero(valor);
            case PORCENTAJE -> esNumero(valor) && new BigDecimal(valor).signum() >= 0
                    && new BigDecimal(valor).compareTo(BigDecimal.valueOf(100)) <= 0;
            case BOOLEANO -> valor.equalsIgnoreCase("true") || valor.equalsIgnoreCase("false");
            case TEXTO -> true;
        };
        if (!valido) {
            throw new ReglaException("El valor no es válido para el tipo " + tipo);
        }
    }

    private static boolean esNumero(String valor) {
        return valor.matches("-?\\d+(\\.\\d+)?");
    }
}
