package es.uca.iw.decadicadi.puntuacion;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PuntuacionRepository extends JpaRepository<Puntuacion, Long> {

    List<Puntuacion> findByActuacionIdOrderById(Long actuacionId);

    Optional<Puntuacion> findByActuacionIdAndMiembroId(Long actuacionId, Long miembroId);
}
