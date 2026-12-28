package es.uca.iw.decadicadi.premio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PremioRepository extends JpaRepository<Premio, Long> {

    List<Premio> findAllByOrderByFechaConcesionDesc();

    List<Premio> findByAgrupacionIdOrderByFechaConcesionDesc(Long agrupacionId);
}
