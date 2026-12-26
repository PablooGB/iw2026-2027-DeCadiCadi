package es.uca.iw.decadicadi.fase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalTime;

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

    private static final LocalDate DIA = LocalDate.of(2027, 1, 20);
    private static final LocalTime TARDE = LocalTime.of(20, 0);
    private static final LocalTime NOCHE = LocalTime.of(1, 0);

    @Autowired FaseService servicio;
    @Autowired EdicionService ediciones;

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void creaFasesOrdenadasYSesionesQueAcabanDeMadrugada() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        servicio.guardarFase(null, 2027, "Final", 2, null, null);
        Fase primera = servicio.guardarFase(null, 2027, "Clasificatoria", 1, DIA, DIA);

        servicio.guardarSesion(null, primera.getId(), "Sesión 1", DIA, TARDE, NOCHE, null);

        assertThat(servicio.listarFases(2027)).extracting(Fase::getNombre)
                .containsExactly("Clasificatoria", "Final");
        assertThat(servicio.listarSesiones(primera.getId())).hasSize(1);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaRepetidosYFechasFueraDeLaFase() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        Long id = servicio.guardarFase(null, 2027, "Final", 1, DIA, DIA).getId();

        assertThatThrownBy(() -> servicio.guardarFase(null, 2027, "Final", 2, null, null))
                .isInstanceOf(FaseException.class);
        assertThatThrownBy(() -> servicio.guardarSesion(null, id, "Sesión 1", DIA.plusDays(1),
                TARDE, NOCHE, null)).isInstanceOf(FaseException.class);
        assertThatThrownBy(() -> servicio.guardarSesion(null, id, "Sesión 1", DIA,
                TARDE, null, null)).isInstanceOf(FaseException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarFases() {
        assertThatThrownBy(() -> servicio.listarFases(2027))
                .isInstanceOf(AccessDeniedException.class);
    }
}
