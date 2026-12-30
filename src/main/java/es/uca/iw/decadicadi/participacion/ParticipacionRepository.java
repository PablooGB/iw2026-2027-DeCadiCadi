
package es.uca.iw.decadicadi.participacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParticipacionRepository
        extends JpaRepository<Participacion, ParticipacionId> {

    List<Participacion> findByPersona_IdOrderByAgrupacion_NombreAsc(Long idPersona);

    List<Participacion> findByAgrupacion_IdOrderByPersona_ApellidosAsc(Long idAgrupacion);
}
