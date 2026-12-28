package es.uca.iw.decadicadi.sancion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.AgrupacionService;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class SancionServiceTest {

    @Autowired SancionService servicio;
    @Autowired AgrupacionService agrupaciones;
    @Autowired EdicionService ediciones;
    @Autowired UsuarioRepository usuarios;

    @BeforeEach
    void crearResponsable() {
        usuarios.save(new Usuario("Admin", "jefe@example.com", "hash"));
    }

    private Long crearAgrupacion() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        return agrupaciones.guardar(null, 2027, "Los Ejemplares", Modalidad.CHIRIGOTA).getId();
    }

    private Sancion sancionar(Long agrupacion, BigDecimal puntos, EstadoSancion estado) {
        return servicio.guardar(null, agrupacion, "Retraso", "Llegó tarde", puntos,
                LocalDateTime.of(2027, 1, 20, 21, 0), estado);
    }

    @Test
    @WithMockUser(username = "jefe@example.com", roles = "ADMINISTRADOR")
    void soloLasFirmesSonOficiales() {
        Long agrupacion = crearAgrupacion();
        sancionar(agrupacion, BigDecimal.ONE, EstadoSancion.PENDIENTE);
        Long firme = sancionar(agrupacion, null, EstadoSancion.FIRME).getId();

        assertThat(servicio.listar()).hasSize(2);
        assertThat(servicio.listarOficiales()).extracting(Sancion::getId)
                .containsExactly(firme);
    }

    @Test
    @WithMockUser(username = "jefe@example.com", roles = "ADMINISTRADOR")
    void rechazaDatosNoValidos() {
        Long agrupacion = crearAgrupacion();

        assertThatThrownBy(() -> sancionar(-1L, null, EstadoSancion.FIRME))
                .isInstanceOf(SancionException.class);
        assertThatThrownBy(() -> sancionar(agrupacion, new BigDecimal("-1"),
                EstadoSancion.FIRME)).isInstanceOf(SancionException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorSoloVeLasOficiales() {
        assertThat(servicio.listarOficiales()).isEmpty();
        assertThatThrownBy(() -> servicio.listar())
                .isInstanceOf(AccessDeniedException.class);
    }
}
