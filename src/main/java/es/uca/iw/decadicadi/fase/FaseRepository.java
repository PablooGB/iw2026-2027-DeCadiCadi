package es.uca.iw.decadicadi.fase;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FaseRepository extends JpaRepository<Fase, UUID> {

    List<Fase> findByEdicionAnio(Integer anio);

    boolean existsByEdicionAnioAndTipo(Integer anio, TipoFase tipo);
}
