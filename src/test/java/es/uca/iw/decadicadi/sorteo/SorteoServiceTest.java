package es.uca.iw.decadicadi.sorteo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.edicion.EdicionRepository;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.modalidad.Modalidad;

@SpringBootTest(properties = { "app.admin.email=sorteos@example.com",
        "app.admin.password=prueba12345" })
@Transactional
class SorteoServiceTest {

    @Autowired SorteoService servicio;
    @Autowired EdicionService ediciones;
    @Autowired EdicionRepository edicionRepository;
    @Autowired FaseService fases;
    @Autowired AgrupacionRepository agrupaciones;

    private Long preliminar;
    private Long fin;
    private Long agrupacion;

    private void preparar() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        preliminar = fases.guardarFase(null, 2027, "Preliminares", 1, null, null).getId();
        fin = fases.guardarFase(null, 2027, "Final", 2, null, null).getId();
        agrupacion = agrupaciones.save(new Agrupacion(
                edicionRepository.findById(2027).orElseThrow(), "Los de prueba",
                Modalidad.COMPARSA)).getId();
    }

    @Test
    @WithMockUser(username = "sorteos@example.com", roles = "ADMINISTRADOR")
    void sorteaSinRepetirAgrupaciones() {
        preparar();
        Long sorteo = servicio.guardar(null, preliminar, LocalDateTime.now(), null).getId();
        servicio.incorporar(sorteo, agrupacion);
        assertThatThrownBy(() -> servicio.incorporar(sorteo, agrupacion))
                .isInstanceOf(SorteoException.class);

        servicio.realizar(sorteo);

        assertThat(servicio.participantes(sorteo))
                .extracting(AgrupacionSorteo::getOrden).containsExactly(1);
        assertThatThrownBy(() -> servicio.realizar(sorteo))
                .isInstanceOf(SorteoException.class);
    }

    @Test
    @WithMockUser(username = "sorteos@example.com", roles = "ADMINISTRADOR")
    void validaCabezasSoloEnLaPreliminarYRegistraQuien() {
        preparar();
        assertThatThrownBy(() -> servicio.proponer(fin, agrupacion))
                .isInstanceOf(SorteoException.class);

        servicio.resolver(servicio.proponer(preliminar, agrupacion).getId(), true);

        assertThat(servicio.cabezas(preliminar)).singleElement().satisfies(c -> {
            assertThat(c.getValidador().getEmail()).isEqualTo("sorteos@example.com");
            assertThat(c.getFechaValidacion()).isNotNull();
        });
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarSorteos() {
        assertThatThrownBy(() -> servicio.listar(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
