package es.uca.iw.decadicadi.repertorio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.AgrupacionService;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class RepertorioServiceTest {

    @Autowired RepertorioService servicio;
    @Autowired AgrupacionService agrupaciones;
    @Autowired EdicionService ediciones;
    @Autowired UsuarioRepository usuarios;

    private Long prepararAgrupacion() {
        usuarios.save(new Usuario("Admin", "admin@example.com", "hash-de-prueba"));
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);
        return agrupaciones.guardar(null, 2027, "Los Ejemplares", Modalidad.CHIRIGOTA).getId();
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMINISTRADOR")
    void cadaAgrupacionTieneUnSoloRepertorio() {
        Long agrupacion = prepararAgrupacion();

        Long primero = servicio.obtener(agrupacion).getId();

        assertThat(servicio.obtener(agrupacion).getId()).isEqualTo(primero);
        assertThat(servicio.listarComposiciones(agrupacion)).isEmpty();
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMINISTRADOR")
    void soloPublicaLaUltimaLetraDeEdicionesFinalizadas() {
        Long agrupacion = prepararAgrupacion();
        Long id = servicio.crear(agrupacion, "Primer cuplé", TipoComposicion.CUPLE,
                "Letra inicial", null).getId();
        servicio.nuevaVersion(id, "Letra corregida", null, "Errata");
        assertThat(servicio.listarLetrasPublicas()).isEmpty();

        ediciones.actualizar(2027, "COAC 2027", EstadoEdicion.FINALIZADA);
        SecurityContextHolder.clearContext();

        assertThat(servicio.listarLetrasPublicas())
                .extracting(LetraPublica::letra).containsExactly("Letra corregida");
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMINISTRADOR")
    void creaModificaYConservaLasVersiones() {
        Long agrupacion = prepararAgrupacion();
        Long id = servicio.crear(agrupacion, "Primer cuplé", TipoComposicion.CUPLE,
                "Letra inicial", null).getId();

        servicio.modificar(id, "Cuplé del puente", TipoComposicion.CUPLE);
        servicio.nuevaVersion(id, "Letra corregida", null, "Errata");

        assertThat(servicio.listarComposiciones(agrupacion))
                .extracting(Composicion::getNombre).containsExactly("Cuplé del puente");
        assertThat(servicio.listarVersiones(id))
                .extracting(VersionComposicion::getNumero, VersionComposicion::getLetra)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(2, "Letra corregida"),
                        org.assertj.core.groups.Tuple.tuple(1, "Letra inicial"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMINISTRADOR")
    void rechazaDatosNoValidos() {
        Long agrupacion = prepararAgrupacion();
        Long id = servicio.crear(agrupacion, "Popurrí", TipoComposicion.POPURRI,
                "Letra", null).getId();

        assertThatThrownBy(() -> servicio.crear(agrupacion, " ", TipoComposicion.CUPLE,
                null, null)).isInstanceOf(RepertorioException.class);
        assertThatThrownBy(() -> servicio.nuevaVersion(id, "Letra", null, null))
                .isInstanceOf(RepertorioException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarRepertorios() {
        assertThatThrownBy(() -> servicio.listarComposiciones(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
