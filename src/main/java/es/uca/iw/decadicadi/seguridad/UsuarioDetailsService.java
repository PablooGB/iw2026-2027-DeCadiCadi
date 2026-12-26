package es.uca.iw.decadicadi.seguridad;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(email.strip())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String[] roles = usuario.getRoles().stream()
                .map(rol -> rol.getNombre().name())
                .toArray(String[]::new);

        return User.withUsername(usuario.getEmail())
                .password(usuario.getPasswordHash())
                .disabled(!usuario.isActivo())
                .roles(roles)
                .build();
    }
}
