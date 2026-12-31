package es.uca.iw.decadicadi.puntuacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleRepository extends JpaRepository<DetallePuntuacion, DetalleId> {

    List<DetallePuntuacion> findByPuntuacionIdOrderByCriterioOrdenAsc(Long puntuacionId);

    boolean existsByCriterioId(Long criterioId);
}
