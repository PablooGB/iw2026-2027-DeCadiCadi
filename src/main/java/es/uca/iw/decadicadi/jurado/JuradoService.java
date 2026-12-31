package es.uca.iw.decadicadi.jurado;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionRepository;
import es.uca.iw.decadicadi.persona.Persona;
import es.uca.iw.decadicadi.persona.PersonaRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class JuradoService {

    private final JuradoRepository jurados;
    private final MiembroJuradoRepository miembros;
    private final EdicionRepository ediciones;
    private final PersonaRepository personas;

    public JuradoService(JuradoRepository jurados, MiembroJuradoRepository miembros,
            EdicionRepository ediciones, PersonaRepository personas) {
        this.jurados = jurados;
        this.miembros = miembros;
        this.ediciones = ediciones;
        this.personas = personas;
    }

    // Cada edición tiene un único jurado: se crea la primera vez que se pide
    @Transactional
    public Jurado obtener(Integer anio) {
        return jurados.findByEdicionAnio(anio)
                .orElseGet(() -> jurados.save(new Jurado(ediciones.findById(anio)
                        .orElseThrow(() -> new JuradoException("La edición no existe")))));
    }

    public List<MiembroJurado> listarMiembros(Long juradoId) {
        return miembros.findByJuradoIdOrderByCargoAsc(juradoId);
    }

    @Transactional
    public Jurado actualizar(Integer anio, LocalDate constitucion, EstadoJurado estado) {
        Jurado jurado = obtener(anio);
        if (estado == null) {
            throw new JuradoException("Selecciona un estado");
        }
        if (estado != EstadoJurado.PENDIENTE && listarMiembros(jurado.getId()).isEmpty()) {
            throw new JuradoException("El jurado necesita al menos un miembro");
        }
        jurado.cambiarDatos(constitucion, estado);
        return jurado;
    }

    @Transactional
    public MiembroJurado incorporar(Integer anio, Long personaId, Cargo cargo,
            LocalDate inicio, LocalDate fin) {
        Jurado jurado = obtener(anio);
        comprobarAbierto(jurado);
        if (personaId == null) {
            throw new JuradoException("Selecciona una persona");
        }
        Persona persona = personas.findById(personaId)
                .orElseThrow(() -> new JuradoException("La persona no existe"));
        if (miembros.existsByJuradoIdAndPersonaId(jurado.getId(), personaId)) {
            throw new JuradoException("Esa persona ya forma parte del jurado");
        }
        validar(cargo, inicio, fin);
        MiembroJurado miembro = new MiembroJurado(jurado, persona);
        miembro.cambiarDatos(cargo, inicio, fin);
        return miembros.save(miembro);
    }

    // Para dar de baja a un miembro se indica la fecha de fin y se conserva
    @Transactional
    public void modificar(Long miembroId, Cargo cargo, LocalDate inicio, LocalDate fin) {
        MiembroJurado miembro = miembros.findById(miembroId)
                .orElseThrow(() -> new JuradoException("El miembro no existe"));
        comprobarAbierto(miembro.getJurado());
        validar(cargo, inicio, fin);
        miembro.cambiarDatos(cargo, inicio, fin);
    }

    private static void comprobarAbierto(Jurado jurado) {
        if (jurado.getEstado() == EstadoJurado.CERRADO) {
            throw new JuradoException("El jurado está cerrado");
        }
    }

    private static void validar(Cargo cargo, LocalDate inicio, LocalDate fin) {
        if (cargo == null || inicio == null) {
            throw new JuradoException("El cargo y la fecha de inicio son obligatorios");
        }
        if (fin != null && fin.isBefore(inicio)) {
            throw new JuradoException("La fecha de fin no puede ser anterior a la de inicio");
        }
    }
}
