package es.uca.iw.decadicadi.entidad;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioEntidadRepository
        extends JpaRepository<UsuarioEntidad, UsuarioEntidadId> {

    @EntityGraph(attributePaths = "usuario")
    List<UsuarioEntidad> findByEntidadIdOrderByFechaInicioAsc(Long entidadId);
}
