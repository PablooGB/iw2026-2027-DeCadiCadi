package es.uca.iw.decadicadi.puntuacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.actuacion.ActuacionService;
import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.edicion.EdicionRepository;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.jurado.Cargo;
import es.uca.iw.decadicadi.jurado.EstadoJurado;
import es.uca.iw.decadicadi.jurado.JuradoService;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.persona.PersonaService;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class PuntuacionServiceTest {

    @Autowired PuntuacionService servicio;
    @Autowired CriterioService criterios;
    @Autowired EdicionService ediciones;
    @Autowired EdicionRepository edicionRepository;
    @Autowired FaseService fases;
    @Autowired AgrupacionRepository agrupaciones;
    @Autowired ActuacionService actuaciones;
    @Autowired es.uca.iw.decadicadi.actuacion.ActuacionRepository actuacionRepository;
    @Autowired JuradoService jurados;
    @Autowired PersonaService personas;
    @Autowired es.uca.iw.decadicadi.clasificacion.ClasificacionService clasificaciones;

    private Long actuacion;
    private Long criterio;

    @AfterEach
    void cerrarSesion() {
        SecurityContextHolder.clearContext();
    }

    private void entrar(String email, String rol) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                email, "x", List.of(new SimpleGrantedAuthority("ROLE_" + rol))));
    }

    private void preparar(Cargo cargo) {
        entrar("admin@example.com", "ADMINISTRADOR");
        LocalDate dia = LocalDate.of(2027, 2, 5);
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_CURSO);
        Long fase = fases.guardarFase(null, 2027, "Final", 1, null, null).getId();
        Long sesion = fases.guardarSesion(null, fase, "Sesión 1", dia,
                LocalTime.of(20, 0), LocalTime.of(2, 0), null).getId();
        Long agrupacion = agrupaciones.save(new Agrupacion(
                edicionRepository.findById(2027).orElseThrow(), "Los de prueba",
                Modalidad.COMPARSA)).getId();
        actuacion = actuaciones.registrar(sesion, agrupacion, 1, null).getId();
        criterio = criterios.guardar(null, 2027, Modalidad.COMPARSA, "Pasodoble", "Letra",
                null, BigDecimal.TEN, BigDecimal.ONE, 1).getId();
        Long persona = personas.guardar(null, "Ana", "Pérez", null, "vocal@example.com").getId();
        jurados.incorporar(2027, persona, cargo, dia.minusDays(1), null);
        jurados.actualizar(2027, null, EstadoJurado.ACTIVO);
    }

    @Test
    void elVocalEnviaYLaRectificacionConservaLaNotaOriginal() {
        preparar(Cargo.VOCAL_TITULAR);
        entrar("vocal@example.com", "JURADO");
        servicio.puntuar(actuacion, Map.of(criterio, BigDecimal.valueOf(7)), true);
        Long id = servicio.miPuntuacion(actuacion).orElseThrow().getId();
        assertThatThrownBy(() -> servicio.puntuar(actuacion,
                Map.of(criterio, BigDecimal.ONE), true)).isInstanceOf(PuntuacionException.class);

        entrar("admin@example.com", "ADMINISTRADOR");
        servicio.rectificar(id, criterio, BigDecimal.valueOf(8), "Error al anotar");

        assertThat(servicio.historial(id)).singleElement()
                .satisfies(c -> assertThat(c.getNotaAnterior()).isEqualByComparingTo("7"));
    }

    @Test
    void laClasificacionSumaLasNotasEnviadas() {
        preparar(Cargo.VOCAL_TITULAR);
        entrar("vocal@example.com", "JURADO");
        servicio.puntuar(actuacion, Map.of(criterio, BigDecimal.valueOf(7)), true);
        entrar("admin@example.com", "ADMINISTRADOR");
        var registrada = actuacionRepository.findById(actuacion).orElseThrow();
        Long fase = registrada.getSesion().getFase().getId();
        org.springframework.test.util.ReflectionTestUtils.setField(registrada, "estado",
                es.uca.iw.decadicadi.actuacion.EstadoActuacion.REALIZADA);

        clasificaciones.calcular(fase);
        clasificaciones.calcular(fase);

        assertThat(clasificaciones.listar(fase)).singleElement().satisfies(c -> {
            assertThat(c.getPosicion()).isEqualTo(1);
            assertThat(c.getAcumulada()).isEqualByComparingTo("7");
        });
    }

    @Test
    void noClasificaSiFaltaUnVocalTitular() {
        preparar(Cargo.VOCAL_TITULAR);
        Long otra = personas.guardar(null, "Luis", "García", null, "otro@example.com").getId();
        jurados.incorporar(2027, otra, Cargo.VOCAL_TITULAR, LocalDate.of(2027, 1, 1), null);
        entrar("vocal@example.com", "JURADO");
        servicio.puntuar(actuacion, Map.of(criterio, BigDecimal.valueOf(7)), true);
        entrar("admin@example.com", "ADMINISTRADOR");
        var registrada = actuacionRepository.findById(actuacion).orElseThrow();
        org.springframework.test.util.ReflectionTestUtils.setField(registrada, "estado",
                es.uca.iw.decadicadi.actuacion.EstadoActuacion.REALIZADA);

        assertThatThrownBy(() -> clasificaciones.calcular(
                registrada.getSesion().getFase().getId()))
                .hasMessageContaining("Faltan puntuaciones");
    }

    @Test
    void laPresidenciaNoPuntua() {
        preparar(Cargo.PRESIDENCIA);
        entrar("vocal@example.com", "JURADO");

        assertThatThrownBy(() -> servicio.puntuar(actuacion,
                Map.of(criterio, BigDecimal.ONE), true)).isInstanceOf(PuntuacionException.class);
    }

    @Test
    void laNotaNoSuperaElMaximoYElAdminNoPuntua() {
        preparar(Cargo.VOCAL_SUPLENTE);
        assertThatThrownBy(() -> servicio.puntuar(actuacion, Map.of(criterio, BigDecimal.ONE),
                true)).isInstanceOf(AccessDeniedException.class);
        entrar("vocal@example.com", "JURADO");

        assertThatThrownBy(() -> servicio.puntuar(actuacion,
                Map.of(criterio, BigDecimal.valueOf(11)), true))
                .isInstanceOf(PuntuacionException.class);
    }
}
