
package es.uca.iw.decadicadi.agrupacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AgrupacionRepository extends JpaRepository<Agrupacion, Long> {

    List<Agrupacion> findByEdicionAnioOrderByNombreAsc(Integer anio);

    // Sin inscripción (alta del administrador) o con la inscripción validada
    @Query("""
            select a from Agrupacion a where not exists (
                select i.id from Inscripcion i where i.agrupacion = a
                and i.estado <> es.uca.iw.decadicadi.inscripcion.EstadoInscripcion.VALIDADA)
            """)
    List<Agrupacion> findPublicas();

    boolean existsByEdicionAnioAndNombreIgnoreCase(Integer anio, String nombre);
}

