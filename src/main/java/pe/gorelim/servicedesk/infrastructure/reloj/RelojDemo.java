package pe.gorelim.servicedesk.infrastructure.reloj;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.IReloj;

import java.time.Duration;
import java.time.Instant;

/**
 * Reloj desplazable del perfil demo: el tiempo sigue corriendo, pero con un desplazamiento
 * que se puede fijar o adelantar para demostrar el escalamiento sin esperar horas hábiles reales.
 */
@Component
@Profile("demo")
public class RelojDemo implements IReloj {

    private volatile Duration desplazamiento = Duration.ZERO;

    @Override
    public Instant ahora() {
        return Instant.now().plus(desplazamiento);
    }

    public void fijar(Instant instante) {
        desplazamiento = Duration.between(Instant.now(), instante);
    }

    public void adelantar(Duration duracion) {
        desplazamiento = desplazamiento.plus(duracion);
    }

    public void restablecer() {
        desplazamiento = Duration.ZERO;
    }
}
