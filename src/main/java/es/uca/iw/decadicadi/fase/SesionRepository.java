package es.uca.iw.decadicadi.fase;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionRepository extends JpaRepository<Sesion, Long> {

    List<Sesion> findByFaseIdOrderByFechaAscHoraInicioAsc(Long faseId);

    List<Sesion> findByFaseEdicionAnioOrderByFechaAscHoraInicioAsc(Integer anio);
}
