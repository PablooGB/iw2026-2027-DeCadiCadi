package es.uca.iw.decadicadi.edicion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EdicionRepository extends JpaRepository<Edicion, Integer> {

    List<Edicion> findAllByOrderByAnioDesc();
}
