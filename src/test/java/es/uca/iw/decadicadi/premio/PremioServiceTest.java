package es.uca.iw.decadicadi.premio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.AgrupacionService;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.entidad.EntidadService;
import es.uca.iw.decadicadi.modalidad.Modalidad;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class PremioServiceTest {

    @Autowired PremioService servicio;
    @Autowired AgrupacionService agrupaciones;
    @Autowired EdicionService ediciones;
    @Autowired EntidadService entidades;

    private Long crearAgrupacion(String nombre) {
        return agrupaciones.guardar(null, 2027, nombre, Modalidad.CHIRIGOTA).getId();
    }

    private Premio premiar(Long agrupacion, Long entidad, BigDecimal importe) {
        return servicio.guardar(null, agrupacion, entidad, "Primer premio", null, "PRIMERO",
                LocalDate.of(2027, 2, 6), importe);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void registraYConsultaPorAgrupacion() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        Long ganadora = crearAgrupacion("Los Ejemplares");
        Long otra = crearAgrupacion("Los Otros");
        Long entidad = entidades.guardar(null, "Peña", "Peña", "G00000000",
                null, null, null).getId();

        premiar(ganadora, entidad, new BigDecimal("100.50"));
        premiar(otra, null, null);

        assertThat(servicio.listar(null)).hasSize(2);
        assertThat(servicio.listar(ganadora))
                .extracting(p -> p.getEntidad().getNombre())
                .containsExactly("Peña");
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void cualquieraConsultaLosPremios() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.FINALIZADA);
        premiar(crearAgrupacion("Los Ejemplares"), null, null);
        SecurityContextHolder.clearContext();

        assertThat(servicio.listarPublicos()).hasSize(1);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaDatosNoValidos() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        Long agrupacion = crearAgrupacion("Los Ejemplares");

        assertThatThrownBy(() -> premiar(-1L, null, null))
                .isInstanceOf(PremioException.class);
        assertThatThrownBy(() -> premiar(agrupacion, -1L, null))
                .isInstanceOf(PremioException.class);
        assertThatThrownBy(() -> premiar(agrupacion, null, new BigDecimal("-1")))
                .isInstanceOf(PremioException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void soloElAdministradorGestionaPremios() {
        assertThatThrownBy(() -> servicio.listar(null))
                .isInstanceOf(AccessDeniedException.class);
    }
}
