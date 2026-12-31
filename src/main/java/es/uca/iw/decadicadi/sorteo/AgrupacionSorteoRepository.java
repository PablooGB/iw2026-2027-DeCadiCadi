package es.uca.iw.decadicadi.sorteo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AgrupacionSorteoRepository
        extends JpaRepository<AgrupacionSorteo, ParticipanteId> {

    List<AgrupacionSorteo> findBySorteoIdOrderByOrdenAsc(Long sorteoId);
}
