package es.uca.iw.decadicadi.usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Crea el primer administrador con datos que NO están en el repositorio
@Component
@Order(2)
public class AdministradorInicial implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdministradorInicial(UsuarioRepository usuarios, RolRepository roles,
            PasswordEncoder encoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
        this.email = email.strip();
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank()
                || usuarios.existsByEmailIgnoreCase(email)) {
            return;
        }
        Usuario admin = new Usuario("Administrador", email, encoder.encode(password));
        admin.asignarRol(roles.findByNombre(NombreRol.ADMINISTRADOR).orElseThrow());
        usuarios.save(admin);
    }
}
