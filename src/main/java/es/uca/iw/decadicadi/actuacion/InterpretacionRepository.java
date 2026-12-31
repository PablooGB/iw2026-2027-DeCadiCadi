package es.uca.iw.decadicadi.actuacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InterpretacionRepository
        extends JpaRepository<Interpretacion, InterpretacionId> {

    List<Interpretacion> findByActuacionIdOrderByOrdenAsc(Long actuacionId);
}
