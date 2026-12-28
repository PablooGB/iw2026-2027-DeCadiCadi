
package es.uca.iw.decadicadi.participacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetalleParticipacionRepository
        extends JpaRepository<DetalleParticipacion, DetalleParticipacionId> {

    List<DetalleParticipacion> findByParticipacionId(
            ParticipacionId participacionId);

    List<DetalleParticipacion> findByTipoParticipacionId(
            Long tipoParticipacionId);

    boolean existsByParticipacionId(ParticipacionId participacionId);

    boolean existsByParticipacion_Agrupacion_IdAndPortavozTrueAndIdNot(
            Long idAgrupacion,
            DetalleParticipacionId idDetalle);
}
