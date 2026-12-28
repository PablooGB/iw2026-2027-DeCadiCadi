package es.uca.iw.decadicadi.publicacion;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VersionPublicacionRepository extends JpaRepository<VersionPublicacion, Long> {

    @EntityGraph(attributePaths = { "creador", "aprobador" })
    List<VersionPublicacion> findByPublicacionIdOrderByNumeroDesc(Long publicacionId);

    List<VersionPublicacion> findByEstadoOrderByFechaAprobacionDesc(EstadoVersion estado);
}
