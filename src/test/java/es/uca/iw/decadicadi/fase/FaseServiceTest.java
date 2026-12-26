package es.uca.iw.decadicadi.fase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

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
class FaseServiceTest {

    private static final LocalDateTime INICIO = LocalDateTime.of(2027, 1, 20, 20, 0);

    @Autowired FaseService servicio;
    @Autowired EdicionService ediciones;

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void creaFasesOrdenadasYSusSesiones() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        servicio.crearFase(2027, TipoFase.FINAL);
        Fase primera = servicio.crearFase(2027, TipoFase.CLASIFICATORIA);
        Sesion sesion = servicio.crearSesion(primera.getId(), INICIO, "Gran Teatro Falla");

        servicio.actualizarSesion(sesion.getId(), INICIO.plusDays(1), "Gran Teatro Falla");

        assertThat(servicio.listarFases(2027)).extracting(Fase::getTipo)
                .containsExactly(TipoFase.CLASIFICATORIA, TipoFase.FINAL);
        assertThat(servicio.listarSesiones(primera.getId())).extracting(Sesion::getInicio)
                .containsExactly(INICIO.plusDays(1));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaFasesYSesionesRepetidas() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        Fase fase = servicio.crearFase(2027, TipoFase.FINAL);
        servicio.crearSesion(fase.getId(), INICIO, "Gran Teatro Falla");

        assertThatThrownBy(() -> servicio.crearFase(2027, TipoFase.FINAL))
                .isInstanceOf(FaseException.class);
        assertThatThrownBy(() -> servicio.crearFase(2030, TipoFase.FINAL))
                .isInstanceOf(FaseException.class);
        assertThatThrownBy(() -> servicio.crearSesion(fase.getId(), INICIO, "Otro"))
                .isInstanceOf(FaseException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarFases() {
        assertThatThrownBy(() -> servicio.listarFases(2027))
                .isInstanceOf(AccessDeniedException.class);
    }
}
