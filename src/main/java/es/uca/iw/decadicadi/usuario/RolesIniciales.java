package es.uca.iw.decadicadi.usuario;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class RolesIniciales implements CommandLineRunner {

    private final RolRepository roles;

    public RolesIniciales(RolRepository roles) {
        this.roles = roles;
    }

    @Override
    public void run(String... args) {
        for (NombreRol nombre : NombreRol.values()) {
            if (roles.findByNombre(nombre).isEmpty()) {
                roles.save(new Rol(nombre));
            }
        }
    }
}
