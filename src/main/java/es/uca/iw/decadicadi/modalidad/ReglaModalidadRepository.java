package es.uca.iw.decadicadi.modalidad;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReglaModalidadRepository extends JpaRepository<ReglaModalidad, Long> {

    List<ReglaModalidad> findByEdicionAnioOrderByModalidadAscNombreAsc(Integer anio);
}
