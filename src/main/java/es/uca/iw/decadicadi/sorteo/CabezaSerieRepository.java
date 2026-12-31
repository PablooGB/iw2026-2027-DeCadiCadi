package es.uca.iw.decadicadi.sorteo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CabezaSerieRepository extends JpaRepository<CabezaSerie, Long> {

    List<CabezaSerie> findByFaseIdOrderById(Long faseId);
}
