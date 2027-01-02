package es.uca.iw.decadicadi.clasificacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClasificacionRepository extends JpaRepository<Clasificacion, Long> {

    List<Clasificacion> findByFaseIdOrderByPosicionAsc(Long faseId);
}
