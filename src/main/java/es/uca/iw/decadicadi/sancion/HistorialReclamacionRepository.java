package es.uca.iw.decadicadi.sancion;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialReclamacionRepository
        extends JpaRepository<HistorialReclamacion, Long> {

    @EntityGraph(attributePaths = "usuario")
    List<HistorialReclamacion> findByReclamacionIdOrderByIdAsc(Long reclamacionId);
}
