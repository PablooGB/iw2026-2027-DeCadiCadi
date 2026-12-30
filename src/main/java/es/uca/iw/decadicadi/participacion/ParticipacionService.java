
package es.uca.iw.decadicadi.participacion;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.persona.Persona;
import es.uca.iw.decadicadi.persona.PersonaRepository;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ParticipacionService {

    private final ParticipacionRepository participaciones;
    private final DetalleParticipacionRepository detalles;
    private final TipoParticipacionRepository tipos;
    private final PersonaRepository personas;
    private final AgrupacionRepository agrupaciones;
    private final HistorialParticipacionRepository historial;
    private final UsuarioRepository usuarios;

    public ParticipacionService(
            ParticipacionRepository participaciones,
            DetalleParticipacionRepository detalles,
            TipoParticipacionRepository tipos,
            PersonaRepository personas,
            AgrupacionRepository agrupaciones,
            HistorialParticipacionRepository historial,
            UsuarioRepository usuarios) {

        this.participaciones = participaciones;
        this.detalles = detalles;
        this.tipos = tipos;
        this.personas = personas;
        this.agrupaciones = agrupaciones;
        this.historial = historial;
        this.usuarios = usuarios;
    }

    private Usuario usuarioActual() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ParticipacionException("El usuario actual no existe"));
    }

    public List<HistorialParticipacion> listarHistorial(
            Long idPersona, Long idAgrupacion) {

        ParticipacionId id = new ParticipacionId(idPersona, idAgrupacion);

        if (!participaciones.existsById(id)) {
            throw new ParticipacionException("La participación no existe");
        }

        return historial.buscarHistorial(id);
    }

    private String describirDetalle(DetalleParticipacion detalle) {
        return "Tipo: " + detalle.getTipoParticipacion().getNombre()
                + "; portavoz: " + detalle.isPortavoz()
                + "; titular: " + detalle.isTitular()
                + "; canta: " + detalle.isCanta()
                + "; habla: " + detalle.isHabla()
                + "; toca instrumento: " + detalle.isTocaInstrumento()
                + "; instrumento: " + detalle.getInstrumento();
    }

    public List<Participacion> listarPorPersona(Long idPersona) {
        if (idPersona == null || !personas.existsById(idPersona)) {
            throw new ParticipacionException("La persona no existe");
        }

        return participaciones
                .findByPersona_IdOrderByAgrupacion_NombreAsc(idPersona);
    }

    public List<Participacion> listarPorAgrupacion(Long idAgrupacion) {
        if (idAgrupacion == null || !agrupaciones.existsById(idAgrupacion)) {
            throw new ParticipacionException("La agrupación no existe");
        }

        return participaciones
                .findByAgrupacion_IdOrderByPersona_ApellidosAsc(idAgrupacion);
    }

    public List<DetalleParticipacion> listarDetallesActivosPorAgrupacion(
                Long idAgrupacion) {

            return detalles.buscarDetallesActivosPorAgrupacion(idAgrupacion);
    }

    public List<DetalleParticipacion> listarDetalles(
            Long idPersona, Long idAgrupacion) {

        ParticipacionId id = new ParticipacionId(idPersona, idAgrupacion);

        Participacion participacion = participaciones.findById(id)
                .orElseThrow(() ->
                        new ParticipacionException("La participación no existe"));

        if (!participacion.isActiva()) {
            throw new ParticipacionException("La participación está dada de baja");
        }

        return detalles.findByParticipacionId(id);
    }

    @Transactional
    public Participacion registrar(
            Long idPersona,
            Long idAgrupacion,
            Long idTipoParticipacion) {

        if (idPersona == null || idAgrupacion == null
                || idTipoParticipacion == null) {
            throw new ParticipacionException(
                    "Selecciona una persona, agrupación y tipo");
        }

        Persona persona = personas.findById(idPersona)
                .orElseThrow(() ->
                        new ParticipacionException("La persona no existe"));

        Agrupacion agrupacion = agrupaciones.findById(idAgrupacion)
                .orElseThrow(() ->
                        new ParticipacionException("La agrupación no existe"));

        TipoParticipacion tipo = tipos.findById(idTipoParticipacion)
                .orElseThrow(() ->
                        new ParticipacionException("El tipo no existe"));

        ParticipacionId id = new ParticipacionId(idPersona, idAgrupacion);

        Participacion participacion;
        String datosAnteriores;

        if (participaciones.existsById(id)) {
            participacion = participaciones.findById(id).orElseThrow();

            if (participacion.isActiva()) {
                throw new ParticipacionException(
                        "La persona ya participa en esta agrupación");
            }

            datosAnteriores = "Participación dada de baja";
            participacion.reactivar();
        } else {
            participacion = new Participacion(persona, agrupacion);
            datosAnteriores = null;
        }

        participaciones.save(participacion);

        DetalleParticipacionId idDetalle =
                new DetalleParticipacionId(participacion.getId(), tipo.getId());

        if (!detalles.existsById(idDetalle)) {
            detalles.save(new DetalleParticipacion(participacion, tipo));
        }

        historial.save(new HistorialParticipacion(
                participacion,
                usuarioActual(),
                "ALTA",
                datosAnteriores,
                "Participación activa. Tipo: " + tipo.getNombre()));

        return participacion;
    }

    @Transactional
    public DetalleParticipacion configurarDetalle(
            Long idPersona,
            Long idAgrupacion,
            Long idTipoParticipacion,
            boolean portavoz,
            boolean titular,
            boolean canta,
            boolean habla,
            boolean tocaInstrumento,
            String instrumento) {

        if (idPersona == null || idAgrupacion == null
                || idTipoParticipacion == null) {
            throw new ParticipacionException(
                    "Selecciona persona, agrupación y tipo");
        }

        ParticipacionId idParticipacion =
                new ParticipacionId(idPersona, idAgrupacion);

        Participacion participacion = participaciones.findById(idParticipacion)
                .orElseThrow(() ->
                        new ParticipacionException("La participación no existe"));

        if (!participacion.isActiva()) {
            throw new ParticipacionException("La participación está dada de baja");
        }

        TipoParticipacion tipo = tipos.findById(idTipoParticipacion)
                .orElseThrow(() ->
                        new ParticipacionException("El tipo no existe"));

        String nombreTipo = tipo.getNombre().strip().toUpperCase();

        if (portavoz && !nombreTipo.equals("COMPONENTE")) {
            throw new ParticipacionException(
                    "Solo un componente puede ser portavoz");
        }

        if (nombreTipo.equals("FIGURANTE")
                && (canta || habla || tocaInstrumento)) {
            throw new ParticipacionException(
                    "Un figurante no puede cantar, hablar ni tocar instrumentos");
        }

        if (tocaInstrumento) {
            if (instrumento == null || instrumento.isBlank()) {
                throw new ParticipacionException(
                        "Indica qué instrumento toca");
            }
            instrumento = instrumento.strip();
        } else {
            instrumento = null;
        }

        DetalleParticipacionId idDetalle =
                new DetalleParticipacionId(
                        participacion.getId(), tipo.getId());

        // Comprobamos si el detalle ya existía antes de recuperarlo o crearlo.
        boolean esNuevo = !detalles.existsById(idDetalle);

        DetalleParticipacion detalle = detalles.findById(idDetalle)
                .orElseGet(() ->
                        new DetalleParticipacion(participacion, tipo));

        // Guardamos una descripción real de los datos anteriores.
        String datosAnteriores = esNuevo
                ? null
                : describirDetalle(detalle);

        if (portavoz
                && detalles
                        .existsByParticipacion_Agrupacion_IdAndPortavozTrueAndIdNot(
                                idAgrupacion, idDetalle)) {
            throw new ParticipacionException(
                    "La agrupación ya tiene un portavoz");
        }

        detalle.cambiarCaracteristicas(
                portavoz, titular, canta, habla,
                tocaInstrumento, instrumento);

        DetalleParticipacion guardado = detalles.save(detalle);

        String datosNuevos = "Tipo: " + tipo.getNombre()
                + "; portavoz: " + portavoz
                + "; titular: " + titular
                + "; canta: " + canta
                + "; habla: " + habla
                + "; toca instrumento: " + tocaInstrumento
                + "; instrumento: " + instrumento;

        historial.save(new HistorialParticipacion(
                participacion,
                usuarioActual(),
                "MODIFICACION",
                datosAnteriores,
                datosNuevos));

        return guardado;
    }

    @Transactional
    public void darDeBaja(Long idPersona, Long idAgrupacion) {

        ParticipacionId id = new ParticipacionId(idPersona, idAgrupacion);

        Participacion participacion = participaciones.findById(id)
                .orElseThrow(() ->
                        new ParticipacionException("La participación no existe"));

        if (!participacion.isActiva()) {
            throw new ParticipacionException(
                    "La participación ya está dada de baja");
        }

        participacion.darDeBaja();
        participaciones.save(participacion);

        historial.save(new HistorialParticipacion(
                participacion,
                usuarioActual(),
                "BAJA",
                "Participación activa",
                "Participación dada de baja"));
    }
}
