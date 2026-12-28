package es.uca.iw.decadicadi.repertorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RepertorioRepository extends JpaRepository<Repertorio, Long> {

    Optional<Repertorio> findByAgrupacionId(Long agrupacionId);
}
