package es.uca.iw.decadicadi.sancion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import es.uca.iw.decadicadi.agrupacion.AgrupacionService;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.edicion.EstadoEdicion;
import es.uca.iw.decadicadi.entidad.EntidadService;
import es.uca.iw.decadicadi.entidad.EstadoAutorizacion;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.usuario.NombreRol;
import es.uca.iw.decadicadi.usuario.RolRepository;
import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@SpringBootTest(properties = { "app.admin.email=", "app.admin.password=" })
@Transactional
class ReclamacionServiceTest {

    @Autowired ReclamacionService servicio;
    @Autowired SancionService sanciones;
    @Autowired AgrupacionService agrupaciones;
    @Autowired EdicionService ediciones;
    @Autowired EntidadService entidades;
    @Autowired UsuarioRepository usuarios;
    @Autowired RolRepository roles;

    private Long sancion;

    @BeforeEach
    void preparar() {
        crear("jefe@example.com", NombreRol.ADMINISTRADOR);
        Usuario ana = crear("ana@example.com", NombreRol.REPRESENTANTE);
        crear("eva@example.com", NombreRol.REPRESENTANTE);
        entrar("jefe@example.com", "ADMINISTRADOR");
        ediciones.crear(2027, "COAC 2027", EstadoEdicion.EN_CURSO);
        Long agrupacion = agrupaciones
                .guardar(null, 2027, "Los Ejemplares", Modalidad.CHIRIGOTA).getId();
        sancion = sanciones.guardar(null, agrupacion, "Retraso", "Llegó tarde", null,
                LocalDateTime.of(2027, 1, 20, 21, 0), EstadoSancion.FIRME).getId();
        Long entidad = entidades.guardar(null, "Peña", "Peña", "G00000000",
                null, null, null).getId();
        entidades.autorizar(entidad, ana.getId(), null, EstadoAutorizacion.ACTIVA,
                LocalDate.now(), null);
    }

    @AfterEach
    void salir() {
        SecurityContextHolder.clearContext();
    }

    private Usuario crear(String email, NombreRol rol) {
        Usuario usuario = new Usuario("Prueba", email, "hash");
        usuario.asignarRol(roles.findByNombre(rol).orElseThrow());
        return usuarios.save(usuario);
    }

    private void entrar(String email, String rol) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, "x",
                        List.of(new SimpleGrantedAuthority("ROLE_" + rol))));
    }

    @Test
    void sePresentaSeResuelveYQuedaElHistorial() {
        entrar("ana@example.com", "REPRESENTANTE");
        Long id = servicio.presentar(sancion, "Había atasco").getId();
        assertThatThrownBy(() -> servicio.presentar(sancion, "Otra vez"))
                .isInstanceOf(SancionException.class);

        entrar("jefe@example.com", "ADMINISTRADOR");
        servicio.revisar(id);
        servicio.resolver(id, false, "No se justifica");

        assertThat(servicio.historial(id)).extracting(HistorialReclamacion::getAccion)
                .containsExactly("PRESENTACION", "CAMBIO_ESTADO", "RESOLUCION");
        assertThatThrownBy(() -> servicio.resolver(id, true, "Cambio de idea"))
                .isInstanceOf(SancionException.class);
    }

    @Test
    void otroRepresentanteNoPuedeVerla() {
        entrar("ana@example.com", "REPRESENTANTE");
        Long id = servicio.presentar(sancion, "Había atasco").getId();

        entrar("eva@example.com", "REPRESENTANTE");

        assertThat(servicio.mias()).isEmpty();
        assertThatThrownBy(() -> servicio.historial(id))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> servicio.listar())
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void sinAutorizacionNoSePuedeReclamar() {
        entrar("eva@example.com", "REPRESENTANTE");

        assertThat(servicio.reclamables()).isEmpty();
        assertThatThrownBy(() -> servicio.presentar(sancion, "Motivo"))
                .isInstanceOf(SancionException.class);
    }
}
