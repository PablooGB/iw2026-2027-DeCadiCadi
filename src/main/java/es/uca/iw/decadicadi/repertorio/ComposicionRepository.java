package es.uca.iw.decadicadi.repertorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import es.uca.iw.decadicadi.edicion.EstadoEdicion;

public interface ComposicionRepository extends JpaRepository<Composicion, Long> {

    List<Composicion> findByRepertorioAgrupacionIdOrderById(Long agrupacionId);

    @Query("""
            select c from Composicion c
            join fetch c.repertorio r
            join fetch r.agrupacion a
            join fetch a.edicion e
            where e.estado = :estado
            order by e.anio desc, a.nombre, c.id
            """)
    List<Composicion> findPorEstadoDeEdicion(@Param("estado") EstadoEdicion estado);
}
