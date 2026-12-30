
package es.uca.iw.decadicadi.persona;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class PersonaServiceTest {

    @Autowired
    PersonaService servicio;

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void registraYModificaPersonas() {
        Long id = servicio.guardar(
                null, "Pablo", "García", "12345678A", "pablo@example.com"
        ).getId();

        servicio.guardar(
                id, "Pablo", "Granado", "12345678A", "pablo@example.com"
        );

        assertThat(servicio.listar())
                .extracting(Persona::getApellidos)
                .containsExactly("Granado");

        assertThat(servicio.buscar(id).getNombre())
                .isEqualTo("Pablo");
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void permiteRegistrarPersonasSinDocumentoNiEmail() {
        Persona persona = servicio.guardar(
                null, "Ana", "López", null, null
        );

        assertThat(persona.getId()).isNotNull();
        assertThat(persona.getDocumentoIdentidad()).isNull();
        assertThat(persona.getEmail()).isNull();
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaDatosObligatoriosInvalidos() {
        assertThatThrownBy(() ->
                servicio.guardar(null, " ", "García", null, null))
                .isInstanceOf(PersonaException.class);

        assertThatThrownBy(() ->
                servicio.guardar(null, "Pablo", " ", null, null))
                .isInstanceOf(PersonaException.class);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaDocumentosDuplicados() {
        servicio.guardar(null, "Pablo", "García",
                "12345678A", null);

        assertThatThrownBy(() ->
                servicio.guardar(null, "Ana", "López",
                        "12345678A", null))
                .isInstanceOf(PersonaException.class);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaEmailsDuplicadosSinDistinguirMayusculas() {
        servicio.guardar(null, "Pablo", "García",
                null, "pablo@example.com");

        assertThatThrownBy(() ->
                servicio.guardar(null, "Ana", "López",
                        null, "PABLO@example.com"))
                .isInstanceOf(PersonaException.class);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaPersonasInexistentes() {
        assertThatThrownBy(() -> servicio.buscar(999999L))
                .isInstanceOf(PersonaException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarPersonas() {
        assertThatThrownBy(() -> servicio.listar())
                .isInstanceOf(AccessDeniedException.class);
    }
}
