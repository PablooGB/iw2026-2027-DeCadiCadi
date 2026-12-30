
package es.uca.iw.decadicadi.participacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HistorialParticipacionRepository
        extends JpaRepository<HistorialParticipacion, Long> {

    @Query("""
            SELECT h
            FROM HistorialParticipacion h
            JOIN FETCH h.usuario
            WHERE h.participacion.id = :id
            ORDER BY h.fecha DESC
            """)
    List<HistorialParticipacion> buscarHistorial(
            @Param("id") ParticipacionId id);
}
