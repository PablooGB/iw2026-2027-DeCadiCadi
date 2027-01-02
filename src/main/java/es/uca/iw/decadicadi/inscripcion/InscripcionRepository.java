package es.uca.iw.decadicadi.inscripcion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    List<Inscripcion> findAllByOrderByFechaInscripcionDesc();

    List<Inscripcion> findByEntidadIdInOrderByFechaInscripcionDesc(List<Long> entidades);
}
