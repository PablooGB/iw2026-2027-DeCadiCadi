package es.uca.iw.decadicadi.seguridad;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.stereotype.Component;

@Component
class RegistroSeguridad {

    private static final Logger log = LoggerFactory.getLogger("security");

    // No se registra ni el correo ni la contraseña tecleados
    @EventListener
    void inicioFallido(AbstractAuthenticationFailureEvent evento) {
        log.warn("event=login_failed reason={}",
                evento.getException().getClass().getSimpleName());
    }
}
