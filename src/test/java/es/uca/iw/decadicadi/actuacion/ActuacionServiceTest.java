package es.uca.iw.decadicadi.actuacion;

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

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.edicion.EdicionRepository;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.repertorio.RepertorioService;
import es.uca.iw.decadicadi.repertorio.TipoComposicion;

// El administrador real hace falta para firmar las versiones del repertorio
@SpringBootTest(properties = { "app.admin.email=actuaciones@example.com",
        "app.admin.password=prueba12345" })
@Transactional
class ActuacionServiceTest {

    @Autowired ActuacionService servicio;
    @Autowired EdicionService ediciones;
    @Autowired EdicionRepository edicionRepository;
    @Autowired FaseService fases;
    @Autowired AgrupacionRepository agrupaciones;
    @Autowired RepertorioService repertorios;

    private Long sesion;
    private Long agrupacion;

    private void preparar() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        Long fase = fases.guardarFase(null, 2027, "Final", 1, null, null).getId();
        sesion = fases.guardarSesion(null, fase, "Sesión 1", LocalDate.of(2027, 2, 5),
                LocalTime.of(20, 0), LocalTime.of(2, 0), null).getId();
        agrupacion = agrupaciones.save(new Agrupacion(
                edicionRepository.findById(2027).orElseThrow(), "Los de prueba",
                Modalidad.COMPARSA)).getId();
    }

    @Test
    @WithMockUser(username = "actuaciones@example.com", roles = "ADMINISTRADOR")
    void registraUnaActuacionConSusComposiciones() {
        preparar();
        Long actuacion = servicio.registrar(sesion, agrupacion, 1, null).getId();
        assertThatThrownBy(() -> servicio.modificar(actuacion, 1, null, null,
                EstadoActuacion.REALIZADA)).isInstanceOf(ActuacionException.class);

        Long composicion = repertorios.crear(agrupacion, "Pasodoble",
                TipoComposicion.values()[0], "Letra", null).getId();
        Long version = repertorios.listarVersiones(composicion).get(0).getId();
        servicio.interpretar(actuacion, composicion, version, 1, null);
        servicio.modificar(actuacion, 1, null, null, EstadoActuacion.REALIZADA);

        assertThat(servicio.interpretaciones(actuacion)).hasSize(1);
        assertThatThrownBy(() -> servicio.retirar(actuacion, composicion))
                .isInstanceOf(ActuacionException.class);

        servicio.modificar(actuacion, 1, null, null, EstadoActuacion.PROGRAMADA);
        servicio.retirar(actuacion, composicion);
        assertThat(servicio.interpretaciones(actuacion)).isEmpty();
    }

    @Test
    @WithMockUser(username = "actuaciones@example.com", roles = "ADMINISTRADOR")
    void unaAgrupacionNoActuaDosVecesEnLaMismaSesion() {
        preparar();
        servicio.registrar(sesion, agrupacion, 1, null);

        assertThatThrownBy(() -> servicio.registrar(sesion, agrupacion, 2, null))
                .isInstanceOf(ActuacionException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarActuaciones() {
        assertThatThrownBy(() -> servicio.listar(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
