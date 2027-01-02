
package es.uca.iw.decadicadi.repertorio;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class RepertorioService {

    private static final int MAXIMO_TEXTO = 15_000;

    private final RepertorioRepository repertorios;
    private final ComposicionRepository composiciones;
    private final VersionComposicionRepository versiones;
    private final AgrupacionRepository agrupaciones;
    private final UsuarioRepository usuarios;

    public RepertorioService(RepertorioRepository repertorios,
            ComposicionRepository composiciones, VersionComposicionRepository versiones,
            AgrupacionRepository agrupaciones, UsuarioRepository usuarios) {
        this.repertorios = repertorios;
        this.composiciones = composiciones;
        this.versiones = versiones;
        this.agrupaciones = agrupaciones;
        this.usuarios = usuarios;
    }

    // Solo administrador
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public Repertorio obtener(Long agrupacionId) {
        return repertorios.findByAgrupacionId(agrupacionId).orElseGet(() -> {
            Agrupacion agrupacion = agrupaciones.findById(agrupacionId)
                    .orElseThrow(() -> new RepertorioException("La agrupación no existe"));
            return repertorios.save(new Repertorio(agrupacion));
        });
    }

    // Consultas: administrador y jurado
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<Composicion> listarComposiciones(Long agrupacionId) {
        return composiciones.findByRepertorioAgrupacionIdOrderById(agrupacionId);
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'JURADO')")
    public List<VersionComposicion> listarVersiones(Long composicionId) {
        return versiones.findByComposicionIdOrderByNumeroDesc(composicionId);
    }

    // Solo ediciones finalizadas y la última versión de cada letra
    @PreAuthorize("permitAll()")
    public List<LetraPublica> listarLetrasPublicas() {
        return composiciones.findPorEstadoDeEdicion(EstadoEdicion.FINALIZADA).stream()
                .flatMap(c -> letraPublica(c).stream())
                .toList();
    }

    private Optional<LetraPublica> letraPublica(Composicion c) {
        Agrupacion agrupacion = c.getRepertorio().getAgrupacion();
        return versiones.findFirstByComposicionIdOrderByNumeroDesc(c.getId())
                .filter(v -> v.getLetra() != null)
                .map(v -> new LetraPublica(agrupacion.getEdicion().getAnio(),
                        agrupacion.getNombre(), c.getNombre(), c.getTipo(), v.getLetra()));
    }

    // Solo administrador
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public Composicion crear(Long agrupacionId, String nombre, TipoComposicion tipo,
            String letra, String contenido) {
        String limpio = validarDatos(nombre, tipo);
        String texto = limpiar(letra);
        String notas = limpiar(contenido);
        Composicion composicion = composiciones.save(
                new Composicion(obtener(agrupacionId), limpio, tipo));
        versiones.save(new VersionComposicion(composicion, 1, texto, notas,
                usuarioActual(), null));
        return composicion;
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public void modificar(Long composicionId, String nombre, TipoComposicion tipo) {
        String limpio = validarDatos(nombre, tipo);
        buscar(composicionId).cambiarDatos(limpio, tipo);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public VersionComposicion nuevaVersion(Long composicionId, String letra, String contenido,
            String motivo) {
        Composicion composicion = buscar(composicionId);
        VersionComposicion ultima = versiones
                .findFirstByComposicionIdOrderByNumeroDesc(composicionId)
                .orElseThrow(() -> new RepertorioException("La composición no tiene versiones"));
        String texto = limpiar(letra);
        String notas = limpiar(contenido);
        if (Objects.equals(texto, ultima.getLetra())
                && Objects.equals(notas, ultima.getContenido())) {
            throw new RepertorioException("No hay cambios respecto a la última versión");
        }
        String razon = limpiar(motivo);
        if (razon != null && razon.length() > 255) {
            throw new RepertorioException("El motivo no puede superar los 255 caracteres");
        }
        return versiones.save(new VersionComposicion(composicion, ultima.getNumero() + 1,
                texto, notas, usuarioActual(), razon));
    }

    private Composicion buscar(Long id) {
        return composiciones.findById(id)
                .orElseThrow(() -> new RepertorioException("La composición no existe"));
    }

    private Usuario usuarioActual() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RepertorioException("No se ha encontrado tu usuario"));
    }

    private static String validarDatos(String nombre, TipoComposicion tipo) {
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 150) {
            throw new RepertorioException("El nombre es obligatorio (máximo 150 caracteres)");
        }
        if (tipo == null) {
            throw new RepertorioException("Selecciona un tipo de composición");
        }
        return nombre.strip();
    }

    private static String limpiar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        if (texto.length() > MAXIMO_TEXTO) {
            throw new RepertorioException("El texto supera los " + MAXIMO_TEXTO + " caracteres");
        }
        return texto.strip();
    }
}
