package es.uca.iw.decadicadi.actuacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ActuacionRepository extends JpaRepository<Actuacion, Long> {

    List<Actuacion> findBySesionIdOrderByOrdenAsc(Long sesionId);
}
