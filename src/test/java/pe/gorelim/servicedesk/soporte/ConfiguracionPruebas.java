package pe.gorelim.servicedesk.soporte;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import pe.gorelim.servicedesk.infrastructure.persistencia.IncidenciaJpaRepository;
import pe.gorelim.servicedesk.infrastructure.persistencia.NotificacionJpaRepository;

/** Beans de prueba: reloj controlado y repositorios capaces de simular fallos de persistencia (FE3). */
@TestConfiguration
public class ConfiguracionPruebas {

    @Bean
    @Primary
    public RelojPrueba relojPrueba() {
        return new RelojPrueba();
    }

    @Bean
    @Primary
    public IncidenciaRepositorioConFallo incidenciaRepositorioConFallo(IncidenciaJpaRepository real) {
        return new IncidenciaRepositorioConFallo(real);
    }

    @Bean
    @Primary
    public NotificacionRepositorioConFallo notificacionRepositorioConFallo(NotificacionJpaRepository real) {
        return new NotificacionRepositorioConFallo(real);
    }
}
