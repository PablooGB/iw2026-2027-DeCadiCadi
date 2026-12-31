package es.uca.iw.decadicadi.puntuacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CambioRepository extends JpaRepository<CambioPuntuacion, Long> {

    List<CambioPuntuacion> findByPuntuacionIdOrderByIdAsc(Long puntuacionId);
}
