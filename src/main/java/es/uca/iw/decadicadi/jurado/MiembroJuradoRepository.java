package es.uca.iw.decadicadi.jurado;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MiembroJuradoRepository extends JpaRepository<MiembroJurado, Long> {

    List<MiembroJurado> findByJuradoIdOrderByCargoAsc(Long juradoId);

    boolean existsByJuradoIdAndPersonaId(Long juradoId, Long personaId);

    List<MiembroJurado> findByPersonaEmailIgnoreCase(String email);
}
