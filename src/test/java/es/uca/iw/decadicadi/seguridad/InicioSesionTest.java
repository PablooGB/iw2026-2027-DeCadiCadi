package es.uca.iw.decadicadi.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.security.Principal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.vaadin.flow.server.auth.AccessAnnotationChecker;

import es.uca.iw.decadicadi.usuario.NombreRol;
import es.uca.iw.decadicadi.usuario.RolRepository;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;
import es.uca.iw.decadicadi.usuario.UsuariosView;

@SpringBootTest
@Transactional
class InicioSesionTest {

    @Autowired WebApplicationContext contexto;
    @Autowired UsuarioRepository usuarios;
    @Autowired RolRepository roles;
    @Autowired PasswordEncoder encoder;

    MockMvc mvc;
    Usuario usuario;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        usuario = new Usuario("Prueba", "jurado@example.com", encoder.encode("clave-de-prueba"));
        usuario.asignarRol(roles.findByNombre(NombreRol.JURADO).orElseThrow());
        usuarios.saveAndFlush(usuario);
    }

    @Test
    void entraConCredencialesCorrectasYSusRoles() throws Exception {
        mvc.perform(formLogin().user("JURADO@example.com").password("clave-de-prueba"))
                .andExpect(authenticated().withRoles("JURADO"));
    }

    @Test
    void rechazaUnaContrasenaIncorrecta() throws Exception {
        mvc.perform(formLogin().user("jurado@example.com").password("otra"))
                .andExpect(unauthenticated());
    }

    @Test
    void rechazaUnUsuarioDesactivado() throws Exception {
        usuario.desactivar();
        usuarios.saveAndFlush(usuario);

        mvc.perform(formLogin().user("jurado@example.com").password("clave-de-prueba"))
                .andExpect(unauthenticated());
    }

    @Test
    void cierraLaSesionAbiertaAlDesactivarLaCuenta() throws Exception {
        MockHttpSession sesion = (MockHttpSession) mvc
                .perform(formLogin().user("jurado@example.com").password("clave-de-prueba"))
                .andReturn().getRequest().getSession(false);
        usuario.desactivar();
        usuarios.saveAndFlush(usuario);

        mvc.perform(get("/").session(sesion));

        assertThat(sesion.isInvalid()).isTrue();
    }

    @Test
    void soloElAdministradorPuedeAbrirLaVistaDeUsuarios() {
        AccessAnnotationChecker control = new AccessAnnotationChecker();
        Principal alguien = () -> "alguien@example.com";

        assertThat(control.hasAccess(UsuariosView.class, alguien,
                "ADMINISTRADOR"::equals)).isTrue();
        assertThat(control.hasAccess(UsuariosView.class, alguien,
                "JURADO"::equals)).isFalse();
        assertThat(control.hasAccess(UsuariosView.class, null, rol -> false)).isFalse();
    }
}
