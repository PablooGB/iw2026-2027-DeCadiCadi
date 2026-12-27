
package es.uca.iw.decadicadi.agrupacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AgrupacionRepository extends JpaRepository<Agrupacion, Long> {

    List<Agrupacion> findByEdicionAnioOrderByNombreAsc(Integer anio);

    boolean existsByEdicionAnioAndNombreIgnoreCase(Integer anio, String nombre);
}

