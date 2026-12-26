package es.uca.iw.decadicadi.usuario;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, UUID> {

    Optional<Rol> findByNombre(NombreRol nombre);
}
