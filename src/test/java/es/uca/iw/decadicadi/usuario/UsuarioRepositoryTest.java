package es.uca.iw.decadicadi.usuario;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UsuarioRepositoryTest {

    @Autowired
    UsuarioRepository usuarios;

    @Autowired
    RolRepository roles;

    @Test
    void guardaUnUsuarioConSuRolYLoBuscaPorCorreo() {
        Usuario usuario = new Usuario("Prueba", "Prueba@Example.com", "hash-de-prueba");
        usuario.asignarRol(roles.findByNombre(NombreRol.JURADO).orElseThrow());
        usuarios.saveAndFlush(usuario);

        Usuario guardado = usuarios.findByEmailIgnoreCase("PRUEBA@example.com").orElseThrow();

        assertThat(guardado.isActivo()).isTrue();
        assertThat(guardado.getRoles()).extracting(Rol::getNombre)
                .containsExactly(NombreRol.JURADO);
    }
}
