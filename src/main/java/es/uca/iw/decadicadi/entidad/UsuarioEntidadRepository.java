package es.uca.iw.decadicadi.entidad;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioEntidadRepository
        extends JpaRepository<UsuarioEntidad, UsuarioEntidadId> {

    @EntityGraph(attributePaths = "usuario")
    List<UsuarioEntidad> findByEntidadIdOrderByFechaInicioAsc(Long entidadId);

    @Query("""
            select e from UsuarioEntidad a join a.entidad e
            where a.usuario.id = :usuarioId and a.estado = :estado
              and a.fechaInicio <= :dia and (a.fechaFin is null or a.fechaFin >= :dia)
            order by e.nombre
            """)
    List<Entidad> entidadesAutorizadas(@Param("usuarioId") UUID usuarioId,
            @Param("estado") EstadoAutorizacion estado, @Param("dia") LocalDate dia);

    @Query("""
            select count(a) > 0 from UsuarioEntidad a
            where a.usuario.id = :usuarioId and a.estado = :estado
              and a.fechaInicio <= :dia and (a.fechaFin is null or a.fechaFin >= :dia)
            """)
    boolean tieneAutorizacion(@Param("usuarioId") UUID usuarioId,
            @Param("estado") EstadoAutorizacion estado, @Param("dia") LocalDate dia);
}
