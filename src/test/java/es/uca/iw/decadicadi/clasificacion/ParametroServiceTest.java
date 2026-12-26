package es.uca.iw.decadicadi.clasificacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.modalidad.TipoValor;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class ParametroServiceTest {

    @Autowired ParametroService servicio;
    @Autowired EdicionService ediciones;
    @Autowired FaseService fases;

    private Long crearFase() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        return fases.guardarFase(null, 2027, "Final", 1, null, null).getId();
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void unaFaseAdmiteVariosParametrosModificables() {
        Long fase = crearFase();
        Long id = servicio.guardar(null, fase, "Plazas", null, BigDecimal.valueOf(4),
                TipoValor.NUMERICO).getId();
        servicio.guardar(null, fase, "Arrastra puntos", null, BigDecimal.ONE,
                TipoValor.BOOLEANO);

        servicio.guardar(id, fase, "Plazas", null, BigDecimal.valueOf(5), TipoValor.NUMERICO);

        assertThat(servicio.listar(fase)).extracting(ParametroClasificacion::getNombre)
                .containsExactly("Arrastra puntos", "Plazas");
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaRepetidosYValoresIncoherentes() {
        Long fase = crearFase();
        servicio.guardar(null, fase, "Plazas", null, BigDecimal.TEN, TipoValor.NUMERICO);

        assertThatThrownBy(() -> servicio.guardar(null, fase, "plazas", null, BigDecimal.TEN,
                TipoValor.NUMERICO)).isInstanceOf(ParametroException.class);
        assertThatThrownBy(() -> servicio.guardar(null, fase, "Otro", null, BigDecimal.TEN,
                TipoValor.BOOLEANO)).isInstanceOf(ParametroException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeConsultarlos() {
        assertThatThrownBy(() -> servicio.listar(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
