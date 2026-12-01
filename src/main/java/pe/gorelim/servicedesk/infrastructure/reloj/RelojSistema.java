package pe.gorelim.servicedesk.infrastructure.reloj;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.IReloj;

import java.time.Instant;

/** Reloj real del sistema (todos los perfiles excepto demo). */
@Component
@Profile("!demo")
public class RelojSistema implements IReloj {

    @Override
    public Instant ahora() {
        return Instant.now();
    }
}
