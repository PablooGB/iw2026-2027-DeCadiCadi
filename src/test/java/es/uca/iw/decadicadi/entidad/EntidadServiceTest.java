package es.uca.iw.decadicadi.entidad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;


import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class EntidadServiceTest {

    @Autowired EntidadService servicio;
    @Autowired UsuarioRepository usuarios;

    private Entidad crear(String nif) {
        return servicio.guardar(null, "Peña Ejemplo", "Peña", nif, null, null, null);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void registraYModificaEntidades() {
        Long id = crear("g00000000").getId();

        servicio.guardar(id, "Asociación Ejemplo", "Asociación", "G00000000",
                "info@example.com", null, null);

        assertThat(servicio.listar())
                .extracting(Entidad::getNombre, Entidad::getNif)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(
                        "Asociación Ejemplo", "G00000000"));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaDuplicadosYDatosNoValidos() {
        crear("G00000000");

        assertThatThrownBy(() -> crear("g00000000")).isInstanceOf(EntidadException.class);
        assertThatThrownBy(() -> crear(" ")).isInstanceOf(EntidadException.class);
        assertThatThrownBy(() -> servicio.guardar(null, "Otra", "Peña", "G11111111",
                "sin-arroba", null, null)).isInstanceOf(EntidadException.class);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void hayUnaSolaAutorizacionPorUsuarioYEntidad() {
        Long entidad = crear("G00000000").getId();
        Usuario usuario = usuarios.save(new Usuario("Ana", "ana@example.com", "hash"));
        LocalDate hoy = LocalDate.now();

        servicio.autorizar(entidad, usuario.getId(), null, EstadoAutorizacion.ACTIVA, hoy, null);
        servicio.autorizar(entidad, usuario.getId(), null, EstadoAutorizacion.REVOCADA,
                hoy, hoy);

        assertThat(servicio.listarAutorizaciones(entidad))
                .extracting(UsuarioEntidad::getEstado)
                .containsExactly(EstadoAutorizacion.REVOCADA);
        assertThatThrownBy(() -> servicio.autorizar(entidad, usuario.getId(), null,
                EstadoAutorizacion.ACTIVA, hoy, hoy.minusDays(1)))
                .isInstanceOf(EntidadException.class);
    }

    @Test
    @WithMockUser(username = "ana@example.com", roles = "REPRESENTANTE")
    void unRepresentanteSinAutorizacionNoPuedeGestionar() {
        assertThat(servicio.puedoGestionar(1L)).isFalse();
        assertThatThrownBy(() -> servicio.listar())
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @WithMockUser(username = "ana@example.com", roles = { "ADMINISTRADOR", "REPRESENTANTE" })
    void soloPuedeGestionarConAutorizacionActiva() {
        Long entidad = crear("G00000000").getId();
        Usuario usuario = usuarios.save(new Usuario("Ana", "ana@example.com", "hash"));
        LocalDate hoy = LocalDate.now();

        servicio.autorizar(entidad, usuario.getId(), null, EstadoAutorizacion.ACTIVA, hoy, null);
        assertThat(servicio.puedoGestionar(entidad)).isTrue();

        servicio.autorizar(entidad, usuario.getId(), null, EstadoAutorizacion.REVOCADA, hoy, hoy);
        assertThat(servicio.puedoGestionar(entidad)).isFalse();
    }
}