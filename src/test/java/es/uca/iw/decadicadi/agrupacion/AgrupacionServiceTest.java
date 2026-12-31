
package es.uca.iw.decadicadi.agrupacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.modalidad.Modalidad;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class AgrupacionServiceTest {

    @Autowired
    AgrupacionService servicio;

    @Autowired
    EdicionService ediciones;

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void guardaYModificaAgrupaciones() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);

        Long id = servicio.guardar(null, 2027, "Los Ejemplares", Modalidad.CHIRIGOTA).getId();

        servicio.guardar(id, 2027, "Los Ejemplares Renovados", Modalidad.COMPARSA);

        assertThat(servicio.listar(2027))
                .extracting(Agrupacion::getNombre)
                .containsExactly("Los Ejemplares Renovados");

        assertThat(servicio.listar(2027).get(0).getModalidad())
                .isEqualTo(Modalidad.COMPARSA);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void cualquieraConsultaYFiltraElCatalogo() {
        ediciones.crear(2026, "COAC 2026", EstadoEdicion.FINALIZADA);
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_CURSO);
        servicio.guardar(null, 2026, "La marea", Modalidad.COMPARSA);
        servicio.guardar(null, 2027, "La salinera", Modalidad.COMPARSA);
        servicio.guardar(null, 2027, "Los faroleros", Modalidad.CHIRIGOTA);
        SecurityContextHolder.clearContext();

        var todas = servicio.catalogo();

        assertThat(AgrupacionService.filtrar(todas, "", null, null)).hasSize(3);
        assertThat(AgrupacionService.filtrar(todas, " MAR ", null, null))
                .extracting(Agrupacion::getNombre).containsExactly("La marea");
        assertThat(AgrupacionService.filtrar(todas, "", Modalidad.COMPARSA, 2027))
                .extracting(Agrupacion::getNombre).containsExactly("La salinera");
        assertThat(AgrupacionService.filtrar(todas, "nada", null, null)).isEmpty();
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaNombresDuplicados() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);

        servicio.guardar(null, 2027, "Los Ejemplares", Modalidad.CHIRIGOTA);

        assertThatThrownBy(() ->
                servicio.guardar(null, 2027, "los ejemplares", Modalidad.COMPARSA))
                .isInstanceOf(AgrupacionException.class);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaNombresInvalidos() {
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);

        assertThatThrownBy(() ->
                servicio.guardar(null, 2027, "   ", Modalidad.CHIRIGOTA))
                .isInstanceOf(AgrupacionException.class);

        assertThatThrownBy(() ->
                servicio.guardar(null, 2027, "A".repeat(151), Modalidad.CHIRIGOTA))
                .isInstanceOf(AgrupacionException.class);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaEdicionesInexistentes() {
        assertThatThrownBy(() ->
                servicio.guardar(null, 2099, "Los Ejemplares", Modalidad.CHIRIGOTA))
                .isInstanceOf(AgrupacionException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarAgrupaciones() {
        assertThatThrownBy(() -> servicio.listar(2027))
                .isInstanceOf(AccessDeniedException.class);
    }
}
