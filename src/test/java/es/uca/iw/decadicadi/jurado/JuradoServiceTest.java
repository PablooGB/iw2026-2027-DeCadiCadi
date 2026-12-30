package es.uca.iw.decadicadi.jurado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.persona.PersonaService;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class JuradoServiceTest {

    private static final LocalDate DIA = LocalDate.of(2027, 1, 10);

    @Autowired JuradoService servicio;
    @Autowired EdicionService ediciones;
    @Autowired PersonaService personas;

    private Long preparar() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        return personas.guardar(null, "Ana", "Pérez", null, null).getId();
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void cadaEdicionTieneUnJuradoSinMiembrosRepetidos() {
        Long persona = preparar();
        Long jurado = servicio.obtener(2027).getId();
        servicio.incorporar(2027, persona, Cargo.PRESIDENCIA, DIA, null);

        assertThat(servicio.obtener(2027).getId()).isEqualTo(jurado);
        assertThat(servicio.listarMiembros(jurado)).hasSize(1);
        assertThatThrownBy(() -> servicio.incorporar(2027, persona, Cargo.SECRETARIA, DIA, null))
                .isInstanceOf(JuradoException.class);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void validaEstadosYFechas() {
        Long persona = preparar();

        assertThatThrownBy(() -> servicio.actualizar(2027, DIA, EstadoJurado.ACTIVO))
                .isInstanceOf(JuradoException.class);
        assertThatThrownBy(() -> servicio.incorporar(2027, persona, Cargo.VOCAL_TITULAR,
                DIA, DIA.minusDays(1))).isInstanceOf(JuradoException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarElJurado() {
        assertThatThrownBy(() -> servicio.listarMiembros(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
