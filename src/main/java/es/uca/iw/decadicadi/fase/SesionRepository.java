package es.uca.iw.decadicadi.fase;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionRepository extends JpaRepository<Sesion, UUID> {

    List<Sesion> findByFaseIdOrderByInicioAsc(UUID faseId);

    Optional<Sesion> findByFaseIdAndInicio(UUID faseId, LocalDateTime inicio);
}
