
package es.uca.iw.decadicadi.participacion;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoParticipacionRepository
        extends JpaRepository<TipoParticipacion, Long> {

    Optional<TipoParticipacion> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);
}
