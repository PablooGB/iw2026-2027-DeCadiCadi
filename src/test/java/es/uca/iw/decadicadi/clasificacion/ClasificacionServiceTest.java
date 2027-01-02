package es.uca.iw.decadicadi.clasificacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.fase.FaseService;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class ClasificacionServiceTest {

    @Autowired ClasificacionService servicio;
    @Autowired EdicionService ediciones;
    @Autowired FaseService fases;

    @Test
    void descartaLaNotaMayorYLaMenorSoloSiSePide() {
        List<BigDecimal> notas = List.of(BigDecimal.valueOf(10), BigDecimal.valueOf(70),
                BigDecimal.valueOf(80), BigDecimal.valueOf(100));

        assertThat(ClasificacionService.total(notas, true)).isEqualByComparingTo("150");
        assertThat(ClasificacionService.total(notas, false)).isEqualByComparingTo("260");
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void noCalculaUnaFaseSinActuacionesRealizadas() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_CURSO);
        Long fase = fases.guardarFase(null, 2027, "Final", 1, null, null).getId();

        assertThatThrownBy(() -> servicio.calcular(fase))
                .isInstanceOf(ClasificacionException.class);
    }

    @Test
    @WithMockUser(roles = "JURADO")
    void quienNoEsAdministradorNoPuedeCalcular() {
        assertThatThrownBy(() -> servicio.calcular(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
