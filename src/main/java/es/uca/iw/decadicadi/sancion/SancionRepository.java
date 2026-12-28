package es.uca.iw.decadicadi.sancion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SancionRepository extends JpaRepository<Sancion, Long> {

    List<Sancion> findAllByOrderByFechaImposicionDesc();

    List<Sancion> findByEstadoOrderByFechaImposicionDesc(EstadoSancion estado);
}
