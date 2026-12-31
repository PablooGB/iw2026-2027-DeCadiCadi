package es.uca.iw.decadicadi.sorteo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SorteoRepository extends JpaRepository<Sorteo, Long> {

    List<Sorteo> findByFaseIdOrderByFechaAsc(Long faseId);
}
