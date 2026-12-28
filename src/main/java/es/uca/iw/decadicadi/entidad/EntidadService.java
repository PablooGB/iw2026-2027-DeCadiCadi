package es.uca.iw.decadicadi.entidad;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class EntidadService {

    private final EntidadRepository entidades;
    private final UsuarioEntidadRepository autorizaciones;
    private final UsuarioRepository usuarios;

    public EntidadService(EntidadRepository entidades,
            UsuarioEntidadRepository autorizaciones, UsuarioRepository usuarios) {
        this.entidades = entidades;
        this.autorizaciones = autorizaciones;
        this.usuarios = usuarios;
    }

    public List<Entidad> listar() {
        return entidades.findAllByOrderByNombreAsc();
    }

    // id == null significa alta
    @Transactional
    public Entidad guardar(Long id, String nombre, String tipo, String nif, String email,
            String telefono, String direccion) {
        String nombreLimpio = obligatorio(nombre, 150, "El nombre");
        String tipoLimpio = obligatorio(tipo, 30, "El tipo");
        String nifLimpio = obligatorio(nif, 20, "El NIF/CIF").toUpperCase(Locale.ROOT);
        String correo = opcional(email, 150, "El correo");
        if (correo != null && !correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new EntidadException("El correo no es válido");
        }
        String telefonoLimpio = opcional(telefono, 20, "El teléfono");
        String direccionLimpia = opcional(direccion, 255, "La dirección");
        if (entidades.findByNif(nifLimpio)
                .filter(otra -> !Objects.equals(otra.getId(), id))
                .isPresent()) {
            throw new EntidadException("Ya existe una entidad con ese NIF/CIF");
        }
        Entidad entidad = id == null ? Entidad.nueva() : buscar(id);
        entidad.cambiarDatos(nombreLimpio, tipoLimpio, nifLimpio, correo, telefonoLimpio,
                direccionLimpia);
        return entidades.save(entidad);
    }

    public List<UsuarioEntidad> listarAutorizaciones(Long entidadId) {
        return autorizaciones.findByEntidadIdOrderByFechaInicioAsc(entidadId);
    }

    // Hay una autorización por pareja usuario-entidad: si ya existe, se actualiza
    @Transactional
    public UsuarioEntidad autorizar(Long entidadId, UUID usuarioId, String tipo,
            EstadoAutorizacion estado, LocalDate inicio, LocalDate fin) {
        if (usuarioId == null || estado == null || inicio == null) {
            throw new EntidadException("Indica usuario, estado y fecha de inicio");
        }
        if (fin != null && fin.isBefore(inicio)) {
            throw new EntidadException("La fecha de fin no puede ser anterior a la de inicio");
        }
        String tipoLimpio = opcional(tipo, 50, "El tipo de autorización");
        Entidad entidad = buscar(entidadId);
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new EntidadException("El usuario no existe"));
        UsuarioEntidad autorizacion = autorizaciones
                .findById(new UsuarioEntidadId(usuarioId, entidadId))
                .orElseGet(() -> new UsuarioEntidad(usuario, entidad));
        autorizacion.cambiarDatos(tipoLimpio, estado, inicio, fin);
        return autorizaciones.save(autorizacion);
    }

    // Para las inscripciones: ¿puede el usuario actual actuar por esta entidad?
    @PreAuthorize("hasRole('REPRESENTANTE')")
    public boolean puedoGestionar(Long entidadId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarios.findByEmailIgnoreCase(email)
                .flatMap(usuario -> autorizaciones
                        .findById(new UsuarioEntidadId(usuario.getId(), entidadId)))
                .filter(autorizacion -> autorizacion.vigenteEn(LocalDate.now()))
                .isPresent();
    }

    private Entidad buscar(Long id) {
        if (id == null) {
            throw new EntidadException("Selecciona una entidad");
        }
        return entidades.findById(id)
                .orElseThrow(() -> new EntidadException("La entidad no existe"));
    }

    private static String obligatorio(String valor, int maximo, String campo) {
        String limpio = opcional(valor, maximo, campo);
        if (limpio == null) {
            throw new EntidadException(campo + " es obligatorio");
        }
        return limpio;
    }

    private static String opcional(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        if (valor.strip().length() > maximo) {
            throw new EntidadException(campo + " admite como máximo " + maximo + " caracteres");
        }
        return valor.strip();
    }
}
