package es.uca.iw.decadicadi.edicion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class EdicionServiceTest {

    @Autowired EdicionService servicio;

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void elAdministradorCreaYModificaEdiciones() {
        Edicion edicion = servicio.crear(2027, " COAC 2027 ", EstadoEdicion.EN_PREPARACION);

        servicio.actualizar(2027, "COAC 2027", EstadoEdicion.EN_CURSO);

        assertThat(edicion.getEstado()).isEqualTo(EstadoEdicion.EN_CURSO);
        assertThat(servicio.listar()).extracting(Edicion::getAnio).containsExactly(2027);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void rechazaDuplicadosYDatosNoValidos() {
        servicio.crear(2027, "COAC 2027", EstadoEdicion.EN_PREPARACION);

        assertThatThrownBy(() -> servicio.crear(2027, "Otra", EstadoEdicion.EN_CURSO))
                .isInstanceOf(EdicionException.class);
        assertThatThrownBy(() -> servicio.crear(null, "Sin año", EstadoEdicion.EN_CURSO))
                .isInstanceOf(EdicionException.class);
        assertThatThrownBy(() -> servicio.crear(2028, " ", EstadoEdicion.EN_CURSO))
                .isInstanceOf(EdicionException.class);
    }

    @Test
    @WithMockUser(roles = "REPRESENTANTE")
    void quienNoEsAdministradorNoPuedeGestionarEdiciones() {
        assertThatThrownBy(() -> servicio.listar())
                .isInstanceOf(AccessDeniedException.class);
    }
}
