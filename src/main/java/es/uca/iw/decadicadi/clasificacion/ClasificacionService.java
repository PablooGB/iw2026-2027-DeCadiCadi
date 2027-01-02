package es.uca.iw.decadicadi.clasificacion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.actuacion.Actuacion;
import es.uca.iw.decadicadi.actuacion.ActuacionRepository;
import es.uca.iw.decadicadi.actuacion.EstadoActuacion;
import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.fase.FaseRepository;
import es.uca.iw.decadicadi.fase.SesionRepository;
import es.uca.iw.decadicadi.jurado.Cargo;
import es.uca.iw.decadicadi.jurado.JuradoRepository;
import es.uca.iw.decadicadi.jurado.MiembroJuradoRepository;
import es.uca.iw.decadicadi.puntuacion.DetallePuntuacion;
import es.uca.iw.decadicadi.puntuacion.DetalleRepository;
import es.uca.iw.decadicadi.puntuacion.EstadoPuntuacion;
import es.uca.iw.decadicadi.puntuacion.Puntuacion;
import es.uca.iw.decadicadi.puntuacion.PuntuacionRepository;
import es.uca.iw.decadicadi.sancion.EstadoSancion;
import es.uca.iw.decadicadi.sancion.SancionRepository;

@Service
@Transactional(readOnly = true)
public class ClasificacionService {

    private final ClasificacionRepository clasificaciones;
    private final ParametroRepository parametros;
    private final FaseRepository fases;
    private final SesionRepository sesiones;
    private final ActuacionRepository actuaciones;
    private final PuntuacionRepository puntuaciones;
    private final DetalleRepository detalles;
    private final SancionRepository sanciones;
    private final JuradoRepository jurados;
    private final MiembroJuradoRepository miembros;

    public ClasificacionService(ClasificacionRepository clasificaciones,
            ParametroRepository parametros, FaseRepository fases, SesionRepository sesiones,
            ActuacionRepository actuaciones, PuntuacionRepository puntuaciones,
            DetalleRepository detalles, SancionRepository sanciones,
            JuradoRepository jurados, MiembroJuradoRepository miembros) {
        this.clasificaciones = clasificaciones;
        this.parametros = parametros;
        this.fases = fases;
        this.sesiones = sesiones;
        this.actuaciones = actuaciones;
        this.puntuaciones = puntuaciones;
        this.detalles = detalles;
        this.sanciones = sanciones;
        this.jurados = jurados;
        this.miembros = miembros;
    }

    // Puntos y desglose de una agrupación antes de ordenar
    private static class Resultado {
        private Agrupacion agrupacion;
        private BigDecimal total = BigDecimal.ZERO;
        private BigDecimal acumulada;
        private final Map<String, BigDecimal> piezas = new LinkedHashMap<>();
        private final StringBuilder detalle = new StringBuilder();
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<Clasificacion> listar(Long faseId) {
        return clasificaciones.findByFaseIdOrderByPosicionAsc(faseId).stream()
                .sorted(Comparator
                        .comparing((Clasificacion c) -> c.getAgrupacion().getModalidad())
                        .thenComparingInt(Clasificacion::getPosicion))
                .toList();
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public void calcular(Long faseId) {
        Fase fase = fases.findById(faseId)
                .orElseThrow(() -> new ClasificacionException("La fase no existe"));
        List<Fase> todas =
                fases.findByEdicionAnioOrderByOrdenAsc(fase.getEdicion().getAnio());
        if (todas.stream().anyMatch(f -> f.getOrden() > fase.getOrden()
                && !listar(f.getId()).isEmpty())) {
            throw new ClasificacionException(
                    "Ya hay una fase posterior calculada: no se puede recalcular esta");
        }
        Map<String, BigDecimal> reglas = parametros.findByFaseIdOrderByNombreAsc(faseId)
                .stream().collect(Collectors.toMap(p -> p.getNombre().toLowerCase(),
                        ParametroClasificacion::getValor, (a, b) -> a, LinkedHashMap::new));
        boolean descartar = activo(reglas, "descartar extremas");
        boolean arrastra = activo(reglas, "arrastra puntos");

        Map<Long, Resultado> resultados = new LinkedHashMap<>();
        sesiones.findByFaseIdOrderByFechaAscHoraInicioAsc(faseId).stream()
                .flatMap(s -> actuaciones.findBySesionIdOrderByOrdenAsc(s.getId()).stream())
                .filter(a -> a.getEstado() == EstadoActuacion.REALIZADA)
                .forEach(a -> sumar(a, descartar, resultados));
        if (resultados.isEmpty()) {
            throw new ClasificacionException("La fase no tiene actuaciones realizadas");
        }
        penalizar(fase, todas, resultados);
        acumular(fase, todas, arrastra, resultados);
        guardar(fase, reglas, resultados);
    }

    private void sumar(Actuacion actuacion, boolean descartar,
            Map<Long, Resultado> resultados) {
        String nombre = actuacion.getAgrupacion().getNombre();
        List<Puntuacion> validas = puntuaciones
                .findByActuacionIdOrderById(actuacion.getId()).stream()
                .filter(p -> p.getEstado() != EstadoPuntuacion.BORRADOR)
                .toList();
        // Un suplente puede cubrir a un titular: se exigen tantas como titulares
        if (validas.isEmpty() || validas.size() < titulares(actuacion)) {
            throw new ClasificacionException("Faltan puntuaciones enviadas de " + nombre);
        }
        Resultado r = resultados.computeIfAbsent(actuacion.getAgrupacion().getId(),
                id -> new Resultado());
        r.agrupacion = actuacion.getAgrupacion();
        List<BigDecimal> porVocal = new ArrayList<>();
        for (Puntuacion puntuacion : validas) {
            BigDecimal suma = BigDecimal.ZERO;
            for (DetallePuntuacion d : detalles
                    .findByPuntuacionIdOrderByCriterioOrdenAsc(puntuacion.getId())) {
                BigDecimal puntos = d.getNota().multiply(d.getCriterio().getCoeficiente());
                suma = suma.add(puntos);
                r.piezas.merge(d.getCriterio().getNombre(), puntos, BigDecimal::add);
            }
            porVocal.add(suma);
        }
        BigDecimal total = total(porVocal, descartar);
        r.total = r.total.add(total);
        r.detalle.append("Vocales: ").append(porVocal)
                .append(" → ").append(total).append(". ");
    }

    // Vocales titulares del jurado en activo el día de la actuación
    private long titulares(Actuacion actuacion) {
        LocalDate dia = actuacion.getSesion().getFecha();
        Integer anio = actuacion.getSesion().getFase().getEdicion().getAnio();
        return jurados.findByEdicionAnio(anio).stream()
                .flatMap(j -> miembros.findByJuradoIdOrderByCargoAsc(j.getId()).stream())
                .filter(m -> m.getCargo() == Cargo.VOCAL_TITULAR)
                .filter(m -> !dia.isBefore(m.getFechaInicio())
                        && (m.getFechaFin() == null || !dia.isAfter(m.getFechaFin())))
                .count();
    }

    // Suma las notas de los vocales; si se pide y hay tres o más, sin la mayor y la menor
    static BigDecimal total(List<BigDecimal> porVocal, boolean descartarExtremas) {
        BigDecimal suma = porVocal.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (descartarExtremas && porVocal.size() >= 3) {
            suma = suma.subtract(porVocal.stream().max(BigDecimal::compareTo).orElseThrow())
                    .subtract(porVocal.stream().min(BigDecimal::compareTo).orElseThrow());
        }
        return suma.setScale(2, RoundingMode.HALF_UP);
    }

    // Descuenta las sanciones firmes impuestas durante la fase
    private void penalizar(Fase fase, List<Fase> todas, Map<Long, Resultado> resultados) {
        LocalDate desde = inicio(fase);
        LocalDate hasta = todas.stream().filter(f -> f.getOrden() > fase.getOrden())
                .map(this::inicio).filter(d -> d != null).findFirst().orElse(null);
        sanciones.findByEstadoOrderByFechaImposicionDesc(EstadoSancion.FIRME).forEach(s -> {
            Resultado r = resultados.get(s.getAgrupacion().getId());
            LocalDate dia = s.getFechaImposicion().toLocalDate();
            if (r != null && s.getPuntosPenalizacion() != null && !dia.isBefore(desde)
                    && (hasta == null || dia.isBefore(hasta))) {
                r.total = r.total.subtract(s.getPuntosPenalizacion()).max(BigDecimal.ZERO);
                r.detalle.append("Sanción: -").append(s.getPuntosPenalizacion()).append(". ");
            }
        });
    }

    private LocalDate inicio(Fase fase) {
        return sesiones.findByFaseIdOrderByFechaAscHoraInicioAsc(fase.getId()).stream()
                .map(s -> s.getFecha()).findFirst().orElse(null);
    }

    private void acumular(Fase fase, List<Fase> todas, boolean arrastra,
            Map<Long, Resultado> resultados) {
        resultados.values().forEach(r -> r.acumulada = r.total);
        if (!arrastra) {
            return;
        }
        Fase anterior = todas.stream().filter(f -> f.getOrden() < fase.getOrden())
                .reduce((a, b) -> b)
                .orElseThrow(() -> new ClasificacionException("No hay una fase anterior"));
        Map<Long, BigDecimal> previas = listar(anterior.getId()).stream()
                .collect(Collectors.toMap(c -> c.getAgrupacion().getId(),
                        Clasificacion::getAcumulada));
        resultados.forEach((id, r) -> {
            BigDecimal previa = previas.get(id);
            if (previa == null) {
                throw new ClasificacionException("Calcula antes la fase " + anterior.getNombre());
            }
            r.acumulada = r.total.add(previa);
        });
    }

    private void guardar(Fase fase, Map<String, BigDecimal> reglas,
            Map<Long, Resultado> resultados) {
        clasificaciones.deleteAll(listar(fase.getId()));
        clasificaciones.flush();
        for (Resultado r : resultados.values()) {
            List<Resultado> rivales = resultados.values().stream()
                    .filter(o -> o.agrupacion.getModalidad() == r.agrupacion.getModalidad())
                    .toList();
            int posicion = 1 + (int) rivales.stream()
                    .filter(o -> comparar(o, r) > 0).count();
            String modalidad = r.agrupacion.getModalidad().texto().toLowerCase();
            BigDecimal plazas = reglas.getOrDefault("plazas " + modalidad,
                    reglas.getOrDefault("plazas",
                            reglas.get("agrupaciones que pasan")));
            BigDecimal minima = reglas.get("puntuación mínima");
            boolean clasifica = (plazas == null || posicion <= plazas.intValue())
                    && (minima == null || r.acumulada.compareTo(minima) >= 0);
            clasificaciones.save(new Clasificacion(fase, r.agrupacion, posicion, r.total,
                    r.acumulada, clasifica,
                    r.detalle + "Piezas: " + r.piezas + ". Parámetros: " + reglas));
        }
    }

    // Desempata por las piezas en el orden de los criterios
    private static int comparar(Resultado a, Resultado b) {
        int resultado = a.acumulada.compareTo(b.acumulada);
        for (String pieza : a.piezas.keySet()) {
            if (resultado != 0) {
                break;
            }
            resultado = a.piezas.get(pieza)
                    .compareTo(b.piezas.getOrDefault(pieza, BigDecimal.ZERO));
        }
        return resultado;
    }

    private static boolean activo(Map<String, BigDecimal> reglas, String nombre) {
        BigDecimal valor = reglas.get(nombre);
        return valor != null && valor.signum() > 0;
    }
}
