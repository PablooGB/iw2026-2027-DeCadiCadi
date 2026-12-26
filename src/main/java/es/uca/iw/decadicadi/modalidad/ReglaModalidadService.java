package es.uca.iw.decadicadi.modalidad;

import java.util.Comparator;
import java.util.List;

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
        return reglas.findByEdicionAnio(anio).stream()
                .sorted(Comparator.comparing(ReglaModalidad::getModalidad))
                .toList();
    }

    // Crea la regla o modifica la que ya exista para esa edición y modalidad
    @Transactional
    public ReglaModalidad configurar(Integer anio, Modalidad modalidad, Integer min,
            Integer max, Integer figurantes, boolean conCuartos) {
        if (anio == null || modalidad == null) {
            throw new ReglaException("Selecciona la edición y la modalidad");
        }
        if (min == null || max == null || figurantes == null
                || min < 1 || max < min || figurantes < 0) {
            throw new ReglaException(
                    "Revisa los límites: mínimo de 1, máximo no menor y figurantes no negativos");
        }
        if (modalidad == Modalidad.CUARTETO && conCuartos) {
            throw new ReglaException("Los cuartetos no tienen fase de cuartos");
        }
        Edicion edicion = ediciones.findById(anio)
                .orElseThrow(() -> new ReglaException("La edición no existe"));
        ReglaModalidad regla = reglas.findByEdicionAnioAndModalidad(anio, modalidad)
                .orElseGet(() -> new ReglaModalidad(edicion, modalidad));
        regla.configurar(min, max, figurantes, conCuartos);
        return reglas.save(regla);
    }
}
