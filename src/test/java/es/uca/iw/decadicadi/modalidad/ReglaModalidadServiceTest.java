package es.uca.iw.decadicadi.modalidad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class ReglaModalidadServiceTest {

    @Autowired ReglaModalidadService servicio;
    @Autowired EdicionService ediciones;

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void cadaEdicionTieneUnaSolaReglaPorModalidad() {
        ediciones.crear(2026, "COAC 2026", EstadoEdicion.FINALIZADA);
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        servicio.configurar(2026, Modalidad.CORO, 1, 10, 0, true);
        servicio.configurar(2027, Modalidad.CORO, 1, 10, 0, true);

        servicio.configurar(2027, Modalidad.CORO, 2, 20, 1, false);

        assertThat(servicio.listar(2027)).extracting(ReglaModalidad::getMaxComponentes)
                .containsExactly(20);
        assertThat(servicio.listar(2026)).extracting(ReglaModalidad::getMaxComponentes)
                .containsExactly(10);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaReglasIncoherentes() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);

        assertThatThrownBy(() -> servicio.configurar(2027, Modalidad.CORO, 10, 5, 0, true))
                .isInstanceOf(ReglaException.class);
        assertThatThrownBy(() -> servicio.configurar(2027, Modalidad.CUARTETO, 1, 5, 0, true))
                .isInstanceOf(ReglaException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarReglas() {
        assertThatThrownBy(() -> servicio.listar(2027))
                .isInstanceOf(AccessDeniedException.class);
    }
}
