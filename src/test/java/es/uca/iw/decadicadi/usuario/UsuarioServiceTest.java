package es.uca.iw.decadicadi.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class UsuarioServiceTest {

    @Autowired UsuarioService servicio;
    @Autowired PasswordEncoder encoder;

    @Test
    void elRegistroCifraLaContrasenaYAsignaRepresentante() {
        Usuario usuario = servicio.registrar("Ana", "Ana@Example.com", "clave-de-prueba");

        assertThat(usuario.getEmail()).isEqualTo("ana@example.com");
        assertThat(encoder.matches("clave-de-prueba", usuario.getPasswordHash())).isTrue();
        assertThat(usuario.getRoles()).extracting(Rol::getNombre)
                .containsExactly(NombreRol.REPRESENTANTE);
    }

    @Test
    void rechazaDuplicadosYDatosNoValidos() {
        servicio.registrar("Ana", "ana@example.com", "clave-de-prueba");

        assertThatThrownBy(() -> servicio.registrar("Otra", "ANA@example.com", "clave-de-prueba"))
                .isInstanceOf(UsuarioException.class);
        assertThatThrownBy(() -> servicio.registrar("Eva", "sin-arroba", "clave-de-prueba"))
                .isInstanceOf(UsuarioException.class);
        assertThatThrownBy(() -> servicio.registrar("Eva", "eva@example.com", "corta"))
                .isInstanceOf(UsuarioException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarUsuarios() {
        assertThatThrownBy(() -> servicio.listar())
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> servicio.crear("Eva", "eva@example.com", "clave-de-prueba",
                Set.of(NombreRol.ADMINISTRADOR)))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMINISTRADOR")
    void elAdministradorModificaRolesYEstado() {
        Usuario usuario = servicio.crear("Eva", "eva@example.com", "clave-de-prueba",
                Set.of(NombreRol.JURADO));

        servicio.actualizar(usuario.getId(), "Eva María", "eva@example.com", "",
                Set.of(NombreRol.JURADO, NombreRol.REPRESENTANTE), false);

        assertThat(usuario.getNombre()).isEqualTo("Eva María");
        assertThat(usuario.getRoles()).hasSize(2);
        assertThat(usuario.isActivo()).isFalse();
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMINISTRADOR")
    void elAdministradorNoPuedeDesactivarseASiMismo() {
        Usuario admin = servicio.crear("Admin", "admin@example.com", "clave-de-prueba",
                Set.of(NombreRol.ADMINISTRADOR));

        assertThatThrownBy(() -> servicio.actualizar(admin.getId(), "Admin",
                "admin@example.com", "", Set.of(NombreRol.ADMINISTRADOR), false))
                .isInstanceOf(UsuarioException.class);
    }
}
