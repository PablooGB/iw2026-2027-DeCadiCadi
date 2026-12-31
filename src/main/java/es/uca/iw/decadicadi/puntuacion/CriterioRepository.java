package es.uca.iw.decadicadi.puntuacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import es.uca.iw.decadicadi.modalidad.Modalidad;

public interface CriterioRepository extends JpaRepository<CriterioPuntuacion, Long> {

    List<CriterioPuntuacion> findByEdicionAnioAndModalidadOrderByOrdenAsc(Integer anio,
            Modalidad modalidad);
}
