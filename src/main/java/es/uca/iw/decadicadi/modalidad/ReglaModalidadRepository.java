package es.uca.iw.decadicadi.modalidad;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReglaModalidadRepository extends JpaRepository<ReglaModalidad, UUID> {

    List<ReglaModalidad> findByEdicionAnio(Integer anio);

    Optional<ReglaModalidad> findByEdicionAnioAndModalidad(Integer anio, Modalidad modalidad);
}
