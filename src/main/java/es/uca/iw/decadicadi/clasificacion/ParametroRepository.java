package es.uca.iw.decadicadi.clasificacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroRepository extends JpaRepository<ParametroClasificacion, Long> {

    List<ParametroClasificacion> findByFaseIdOrderByNombreAsc(Long faseId);
}
