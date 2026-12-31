package es.uca.iw.decadicadi.jurado;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JuradoRepository extends JpaRepository<Jurado, Long> {

    Optional<Jurado> findByEdicionAnio(Integer anio);
}
