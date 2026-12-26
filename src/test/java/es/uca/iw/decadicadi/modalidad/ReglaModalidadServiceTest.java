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
    void guardaYModificaReglas() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        Long id = servicio.guardar(null, 2027, Modalidad.CORO, "Máximo de cantantes",
                null, "35", TipoValor.NUMERICO).getId();

        servicio.guardar(id, 2027, Modalidad.CORO, "Máximo de cantantes",
                null, "36", TipoValor.NUMERICO);

        assertThat(servicio.listar(2027)).extracting(ReglaModalidad::getValor)
                .containsExactly("36");
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaRepetidasYValoresNoValidos() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        servicio.guardar(null, 2027, Modalidad.CORO, "Cuartos", null, "true", TipoValor.BOOLEANO);

        assertThatThrownBy(() -> servicio.guardar(null, 2027, Modalidad.CORO, "Cuartos",
                null, "false", TipoValor.BOOLEANO)).isInstanceOf(ReglaException.class);
        assertThatThrownBy(() -> servicio.guardar(null, 2027, Modalidad.CORO, "Mínimo",
                null, "diez", TipoValor.NUMERICO)).isInstanceOf(ReglaException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarReglas() {
        assertThatThrownBy(() -> servicio.listar(2027))
                .isInstanceOf(AccessDeniedException.class);
    }
}
