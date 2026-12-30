
package es.uca.iw.decadicadi.participacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("""
            SELECT d
            FROM DetalleParticipacion d
            JOIN FETCH d.participacion p
            JOIN FETCH p.persona
            JOIN FETCH d.tipoParticipacion
            WHERE p.agrupacion.id = :idAgrupacion
              AND p.activa = true
            ORDER BY p.persona.apellidos ASC
            """)
    List<DetalleParticipacion> buscarDetallesActivosPorAgrupacion(
            @Param("idAgrupacion") Long idAgrupacion);
}
