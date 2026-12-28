package es.uca.iw.decadicadi.repertorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VersionComposicionRepository extends JpaRepository<VersionComposicion, Long> {

    @EntityGraph(attributePaths = "usuario")
    List<VersionComposicion> findByComposicionIdOrderByNumeroDesc(Long composicionId);

    Optional<VersionComposicion> findFirstByComposicionIdOrderByNumeroDesc(Long composicionId);
}
