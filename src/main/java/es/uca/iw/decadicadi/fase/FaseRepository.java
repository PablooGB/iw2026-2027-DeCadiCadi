package es.uca.iw.decadicadi.fase;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FaseRepository extends JpaRepository<Fase, Long> {

    List<Fase> findByEdicionAnioOrderByOrdenAsc(Integer anio);
}
