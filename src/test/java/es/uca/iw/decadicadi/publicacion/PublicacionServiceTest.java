package es.uca.iw.decadicadi.publicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class PublicacionServiceTest {

    @Autowired PublicacionService servicio;
    @Autowired EdicionService ediciones;
    @Autowired UsuarioRepository usuarios;

    @BeforeEach
    void crearAutor() {
        usuarios.save(new Usuario("Admin", "jefe@example.com", "hash"));
    }

    private Long publicar() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        return servicio.crear(2027, null, "Calendario", TipoPublicacion.NOTICIA, "Primera")
                .getId();
    }

    @Test
    @WithMockUser(username = "jefe@example.com", roles = "ADMINISTRADOR")
    void conservaVersionesYPublicaLaUltimaAprobada() {
        Long id = publicar();
        assertThat(servicio.listarOficiales()).isEmpty();

        servicio.aprobar(id);
        servicio.modificar(id, "Segunda");

        assertThat(servicio.historial(id)).extracting(VersionPublicacion::getNumero)
                .containsExactly(2, 1);
        assertThat(servicio.listarOficiales()).extracting(VersionPublicacion::getContenido)
                .containsExactly("Primera");

        servicio.aprobar(id);
        assertThat(servicio.listarOficiales()).extracting(VersionPublicacion::getContenido)
                .containsExactly("Segunda");

        servicio.archivar(id);
        assertThat(servicio.listarOficiales()).isEmpty();
    }

    @Test
    @WithMockUser(username = "jefe@example.com", roles = "ADMINISTRADOR")
    void rechazaDatosNoValidos() {
        Long id = publicar();

        assertThatThrownBy(() -> servicio.modificar(id, " "))
                .isInstanceOf(PublicacionException.class);
        assertThatThrownBy(() -> servicio.crear(2027, -1L, "Otra", TipoPublicacion.ANUNCIO,
                "Texto")).isInstanceOf(PublicacionException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionar() {
        assertThat(servicio.listarOficiales()).isEmpty();
        assertThatThrownBy(() -> servicio.listar())
                .isInstanceOf(AccessDeniedException.class);
    }
}
