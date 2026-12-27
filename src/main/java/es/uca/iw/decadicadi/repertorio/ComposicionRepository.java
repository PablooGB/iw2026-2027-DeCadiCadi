package es.uca.iw.decadicadi.repertorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ComposicionRepository extends JpaRepository<Composicion, Long> {

    List<Composicion> findByRepertorioAgrupacionIdOrderById(Long agrupacionId);
}
