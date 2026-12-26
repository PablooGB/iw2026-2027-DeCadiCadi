package es.uca.iw.decadicadi.seguridad;

import java.io.IOException;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Cierra la sesión abierta si la cuenta se desactiva o cambian sus roles
class CuentaVigenteFilter extends OncePerRequestFilter {

    private final UserDetailsService usuarios;

    CuentaVigenteFilter(UserDetailsService usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        Authentication sesion = SecurityContextHolder.getContext().getAuthentication();
        if (sesion != null && sesion.getPrincipal() instanceof UserDetails && !vigente(sesion)) {
            SecurityContextHolder.clearContext();
            HttpSession http = request.getSession(false);
            if (http != null) {
                http.invalidate();
            }
        }
        chain.doFilter(request, response);
    }

    private boolean vigente(Authentication sesion) {
        try {
            UserDetails actual = usuarios.loadUserByUsername(sesion.getName());
            return actual.isEnabled()
                    && roles(actual.getAuthorities()).equals(roles(sesion.getAuthorities()));
        } catch (UsernameNotFoundException e) {
            return false;
        }
    }

    private Set<String> roles(Collection<? extends GrantedAuthority> permisos) {
        return permisos.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(nombre -> nombre.startsWith("ROLE_"))
                .collect(Collectors.toSet());
    }
}
