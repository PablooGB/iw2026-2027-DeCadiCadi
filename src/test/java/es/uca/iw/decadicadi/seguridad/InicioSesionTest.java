package es.uca.iw.decadicadi.seguridad;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import es.uca.iw.decadicadi.usuario.NombreRol;
import es.uca.iw.decadicadi.usuario.RolRepository;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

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
}
