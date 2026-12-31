package es.uca.iw.decadicadi.fase;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionRepository;

// Consulta pública: solo devuelve los datos del calendario
@Service
@Transactional(readOnly = true)
public class CalendarioService {

    public record EdicionPublica(Integer anio, String denominacion) {
    }

    public record Entrada(String fase, String sesion, LocalDate fecha, LocalTime inicio,
            LocalTime fin, String lugar) {
    }

    private final EdicionRepository ediciones;
    private final SesionRepository sesiones;

    public CalendarioService(EdicionRepository ediciones, SesionRepository sesiones) {
        this.ediciones = ediciones;
        this.sesiones = sesiones;
    }

    public List<EdicionPublica> ediciones() {
        return ediciones.findAllByOrderByAnioDesc().stream()
                .map((Edicion e) -> new EdicionPublica(e.getAnio(), e.getDenominacion()))
                .toList();
    }

    public List<Entrada> calendario(Integer anio) {
        return sesiones.findByFaseEdicionAnioOrderByFechaAscHoraInicioAsc(anio).stream()
                .map(s -> new Entrada(s.getFase().getNombre(), s.getNombre(), s.getFecha(),
                        s.getHoraInicio(), s.getHoraFin(), s.getLugar()))
                .toList();
    }
}
