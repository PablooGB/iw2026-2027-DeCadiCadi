package es.uca.iw.decadicadi.usuario;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private static final String SOLO_ADMIN = "hasRole('ADMINISTRADOR')";
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, RolRepository roles,
            PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
    }

    // Registro público: el rol lo decide el sistema, nunca quien se registra
    @Transactional
    public Usuario registrar(String nombre, String email, String password) {
        return nuevo(nombre, email, password, Set.of(NombreRol.REPRESENTANTE));
    }

    @PreAuthorize(SOLO_ADMIN)
    @Transactional
    public Usuario crear(String nombre, String email, String password,
            Set<NombreRol> nombresRol) {
        return nuevo(nombre, email, password, nombresRol);
    }

    @PreAuthorize(SOLO_ADMIN)
    public List<Usuario> listar() {
        return usuarios.findAllByOrderByNombreAsc();
    }

    // Si password está vacía se conserva la anterior
    @PreAuthorize(SOLO_ADMIN)
    @Transactional
    public void actualizar(UUID id, String nombre, String email, String password,
            Set<NombreRol> nombresRol, boolean activo) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new UsuarioException("El usuario no existe"));
        String correo = validarCorreo(email);
        usuarios.findByEmailIgnoreCase(correo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new UsuarioException("Ya existe un usuario con ese correo");
                });
        Set<Rol> nuevosRoles = buscarRoles(nombresRol);

        // Evita que el administrador se quede fuera de la aplicación
        String actual = SecurityContextHolder.getContext().getAuthentication().getName();
        if (usuario.getEmail().equalsIgnoreCase(actual)
                && (!activo || !nombresRol.contains(NombreRol.ADMINISTRADOR))) {
            throw new UsuarioException(
                    "No puedes desactivarte ni quitarte el rol de administrador");
        }

        usuario.cambiarDatos(validarNombre(nombre), correo);
        usuario.reemplazarRoles(nuevosRoles);
        if (password != null && !password.isEmpty()) {
            usuario.cambiarPasswordHash(cifrar(password));
        }
        if (activo) {
            usuario.activar();
        } else {
            usuario.desactivar();
        }
    }

    private Usuario nuevo(String nombre, String email, String password,
            Set<NombreRol> nombresRol) {
        String correo = validarCorreo(email);
        if (usuarios.existsByEmailIgnoreCase(correo)) {
            throw new UsuarioException("Ya existe un usuario con ese correo");
        }
        Usuario usuario = new Usuario(validarNombre(nombre), correo, cifrar(password));
        usuario.reemplazarRoles(buscarRoles(nombresRol));
        return usuarios.save(usuario);
    }

    private String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 100) {
            throw new UsuarioException("El nombre es obligatorio (máximo 100 caracteres)");
        }
        return nombre.strip();
    }

    private String validarCorreo(String email) {
        String correo = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        if (correo.length() > 150 || !CORREO.matcher(correo).matches()) {
            throw new UsuarioException("El correo no es válido");
        }
        return correo;
    }

    private String cifrar(String password) {
        // BCrypt solo admite 72 bytes
        if (password == null || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new UsuarioException("La contraseña debe tener entre 8 y 72 caracteres");
        }
        return encoder.encode(password);
    }

    private Set<Rol> buscarRoles(Set<NombreRol> nombres) {
        if (nombres == null || nombres.isEmpty()) {
            throw new UsuarioException("Selecciona al menos un rol");
        }
        return nombres.stream()
                .map(nombre -> roles.findByNombre(nombre).orElseThrow())
                .collect(Collectors.toSet());
    }
}
