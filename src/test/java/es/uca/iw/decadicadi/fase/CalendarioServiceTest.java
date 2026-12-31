package es.uca.iw.decadicadi.fase;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class CalendarioServiceTest {

    @Autowired CalendarioService calendario;
    @Autowired EdicionService ediciones;
    @Autowired FaseService fases;

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void muestraLasSesionesDeLaEdicionOrdenadasPorFecha() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        Long fase = fases.guardarFase(null, 2027, "Final", 1, null, null).getId();
        LocalDate dia = LocalDate.of(2027, 2, 5);
        LocalTime inicio = LocalTime.of(20, 0);
        fases.guardarSesion(null, fase, "Segunda", dia.plusDays(1), inicio,
                inicio.plusHours(3), null);
        fases.guardarSesion(null, fase, "Primera", dia, inicio, inicio.plusHours(3), null);

        assertThat(calendario.calendario(2027))
                .extracting(CalendarioService.Entrada::sesion)
                .containsExactly("Primera", "Segunda");
    }

    @Test
    @WithAnonymousUser
    void sePuedeConsultarSinIniciarSesion() {
        assertThat(calendario.ediciones()).isEmpty();
    }
}
