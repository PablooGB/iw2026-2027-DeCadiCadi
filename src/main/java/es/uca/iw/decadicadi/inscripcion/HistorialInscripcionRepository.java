package es.uca.iw.decadicadi.inscripcion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialInscripcionRepository
        extends JpaRepository<HistorialInscripcion, Long> {

    List<HistorialInscripcion> findByInscripcionIdOrderByIdAsc(Long inscripcionId);
}
