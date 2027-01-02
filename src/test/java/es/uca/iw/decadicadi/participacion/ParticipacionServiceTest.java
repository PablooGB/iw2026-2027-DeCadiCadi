
package es.uca.iw.decadicadi.participacion;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.persona.PersonaRepository;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ParticipacionServiceTest {

    @Mock
    private ParticipacionRepository participaciones;

    @Mock
    private DetalleParticipacionRepository detalles;

    @Mock
    private TipoParticipacionRepository tipos;

    @Mock
    private PersonaRepository personas;

    @Mock
    private AgrupacionRepository agrupaciones;

    @Mock
    private HistorialParticipacionRepository historial;

    @Mock
    private UsuarioRepository usuarios;

    @InjectMocks
    private ParticipacionService servicio;

    private Participacion participacion;
    private ParticipacionId idParticipacion;

    @BeforeEach
    void preparar() {
        idParticipacion = new ParticipacionId(1L, 10L);
        participacion = mock(Participacion.class);
        lenient().when(participacion.isActiva()).thenReturn(true);
    }

    @Test
    void noPermiteConfigurarParticipacionInexistente() {
        when(participaciones.findById(idParticipacion))
                .thenReturn(Optional.empty());

        assertThrows(ParticipacionException.class,
                () -> servicio.configurarDetalle(
                        1L, 10L, 1L,
                        false, false, false, false, false, null));
    }

    @Test
    void noPermitePortavozQueNoSeaComponente() {
        TipoParticipacion tipo = mock(TipoParticipacion.class);

        when(participaciones.findById(idParticipacion))
                .thenReturn(Optional.of(participacion));
        when(tipos.findById(1L)).thenReturn(Optional.of(tipo));
        when(tipo.getNombre()).thenReturn("FIGURANTE");

        assertThrows(ParticipacionException.class,
                () -> servicio.configurarDetalle(
                        1L, 10L, 1L,
                        true, false, false, false, false, null));
    }

    @Test
    void noPermiteQueUnFiguranteCante() {
        TipoParticipacion tipo = mock(TipoParticipacion.class);

        when(participaciones.findById(idParticipacion))
                .thenReturn(Optional.of(participacion));
        when(tipos.findById(1L)).thenReturn(Optional.of(tipo));
        when(tipo.getNombre()).thenReturn("FIGURANTE");

        assertThrows(ParticipacionException.class,
                () -> servicio.configurarDetalle(
                        1L, 10L, 1L,
                        false, false, true, false, false, null));
    }

    @Test
    void exigeInstrumentoCuandoSeIndicaQueToca() {
        TipoParticipacion tipo = mock(TipoParticipacion.class);

        when(participaciones.findById(idParticipacion))
                .thenReturn(Optional.of(participacion));
        when(tipos.findById(1L)).thenReturn(Optional.of(tipo));
        when(tipo.getNombre()).thenReturn("COMPONENTE");

        assertThrows(ParticipacionException.class,
                () -> servicio.configurarDetalle(
                        1L, 10L, 1L,
                        false, false, false, false, true, " "));
    }

    @Test
    void noPermiteDosPortavocesEnLaMismaAgrupacion() {
        TipoParticipacion tipo = mock(TipoParticipacion.class);

        when(participaciones.findById(idParticipacion))
                .thenReturn(Optional.of(participacion));
        when(tipos.findById(1L)).thenReturn(Optional.of(tipo));
        when(tipo.getNombre()).thenReturn("COMPONENTE");
        when(detalles
                .existsByParticipacion_Agrupacion_IdAndPortavozTrueAndIdNot(
                        eq(10L), any(DetalleParticipacionId.class)))
                .thenReturn(true);

        assertThrows(ParticipacionException.class,
                () -> servicio.configurarDetalle(
                        1L, 10L, 1L,
                        true, false, false, false, false, null));
    }
    @Test
    void listaParticipacionesDeUnaPersona() {
        when(personas.existsById(1L)).thenReturn(true);
        when(participaciones
                .findByPersona_IdOrderByAgrupacion_NombreAsc(1L))
                .thenReturn(java.util.List.of(participacion));

        org.junit.jupiter.api.Assertions.assertThat(
                servicio.listarPorPersona(1L))
                .containsExactly(participacion);
    }

    @Test
    void noListaParticipacionesDeUnaPersonaInexistente() {
        when(personas.existsById(999L)).thenReturn(false);

        assertThrows(ParticipacionException.class,
                () -> servicio.listarPorPersona(999L));

        verify(participaciones, never())
                .findByPersona_IdOrderByAgrupacion_NombreAsc(any());
    }

}
