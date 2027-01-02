package es.uca.iw.decadicadi.inscripcion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionService;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.entidad.EntidadService;
import es.uca.iw.decadicadi.entidad.EstadoAutorizacion;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
@WithMockUser(username = "ana@example.com", roles = { "ADMINISTRADOR", "REPRESENTANTE" })
class InscripcionServiceTest {

    @Autowired InscripcionService servicio;
    @Autowired AgrupacionService agrupaciones;
    @Autowired EdicionService ediciones;
    @Autowired EntidadService entidades;
    @Autowired UsuarioRepository usuarios;

    private Long preparar() {
        Usuario ana = usuarios.save(new Usuario("Ana", "ana@example.com", "hash"));
        ediciones.crear(2028, "COAC 2028", EstadoEdicion.INSCRIPCION_ABIERTA);
        Long entidad = entidades.guardar(null, "Peña", "Peña", "G00000000",
                null, null, null).getId();
        entidades.autorizar(entidad, ana.getId(), null, EstadoAutorizacion.ACTIVA,
                LocalDate.now(), null);
        return entidad;
    }

    @Test
    void unaEntidadGestionaVariasInscripciones() {
        Long entidad = preparar();

        servicio.presentar(entidad, 2028, "La primera", Modalidad.CORO);
        servicio.presentar(entidad, 2028, "La segunda", Modalidad.COMPARSA);

        assertThat(servicio.mias()).hasSize(2);
        assertThatThrownBy(() -> servicio.presentar(entidad, 2028, "la primera", Modalidad.CORO))
                .isInstanceOf(InscripcionException.class);
    }

    @Test
    void soloSeCorrigeSiSeHabilitaYSoloSePublicaValidada() {
        Long entidad = preparar();
        Long id = servicio.presentar(entidad, 2028, "La primera", Modalidad.CORO).getId();
        assertThatThrownBy(() -> servicio.corregir(id, "Otra", Modalidad.CORO))
                .isInstanceOf(InscripcionException.class);
        assertThat(agrupaciones.catalogo()).isEmpty();

        servicio.habilitarCorreccion(id);
        servicio.corregir(id, "Corregida", Modalidad.CORO);
        servicio.validar(id);

        assertThat(agrupaciones.catalogo())
                .extracting(Agrupacion::getNombre).containsExactly("Corregida");
        assertThat(servicio.historial(id)).hasSize(4);
    }

    @Test
    void otraPersonaNoPuedeVerLaInscripcion() {
        Long entidad = preparar();
        Long id = servicio.presentar(entidad, 2028, "La primera", Modalidad.CORO).getId();
        usuarios.save(new Usuario("Otro", "otro@example.com", "hash"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("otro@example.com", "x",
                        List.of(new SimpleGrantedAuthority("ROLE_REPRESENTANTE"))));

        assertThat(servicio.mias()).isEmpty();
        assertThatThrownBy(() -> servicio.historial(id))
                .isInstanceOf(AccessDeniedException.class);
    }
}
