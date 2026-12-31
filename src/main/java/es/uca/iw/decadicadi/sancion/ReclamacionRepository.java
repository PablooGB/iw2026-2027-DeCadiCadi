package es.uca.iw.decadicadi.sancion;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReclamacionRepository extends JpaRepository<Reclamacion, Long> {

    @EntityGraph(attributePaths = "reclamante")
    List<Reclamacion> findAllByOrderByFechaPresentacionDesc();

    @EntityGraph(attributePaths = "reclamante")
    List<Reclamacion> findByReclamanteIdOrderByFechaPresentacionDesc(java.util.UUID usuarioId);

    boolean existsBySancionId(Long sancionId);
}
