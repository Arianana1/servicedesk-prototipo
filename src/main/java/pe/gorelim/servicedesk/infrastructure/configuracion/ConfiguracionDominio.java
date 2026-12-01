package pe.gorelim.servicedesk.infrastructure.configuracion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.gorelim.servicedesk.application.observadores.ObservadorHistorialSla;
import pe.gorelim.servicedesk.application.observadores.ObservadorNotificacionesSla;
import pe.gorelim.servicedesk.domain.creacion.CreadorIncidenciaAplicaciones;
import pe.gorelim.servicedesk.domain.creacion.CreadorIncidenciaInfraestructura;
import pe.gorelim.servicedesk.domain.creacion.RegistroCreadores;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorN1;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorN2;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorNivel;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorSupervisor;
import pe.gorelim.servicedesk.domain.eventos.PublicadorEventosSla;
import pe.gorelim.servicedesk.domain.politicas.IPriorizador;
import pe.gorelim.servicedesk.domain.politicas.MatrizPrioridad;
import pe.gorelim.servicedesk.domain.politicas.ValidadorAdjunto;

import java.util.List;

/** Ensambla los objetos del dominio (que no dependen de Spring) como beans de la aplicación. */
@Configuration
public class ConfiguracionDominio {

    @Bean
    public IPriorizador priorizador() {
        return new MatrizPrioridad();
    }

    @Bean
    public ValidadorAdjunto validadorAdjunto() {
        return new ValidadorAdjunto();
    }

    /** Factory Method: un creador por categoría, entregados ya construidos al registro. */
    @Bean
    public RegistroCreadores registroCreadores() {
        return new RegistroCreadores(List.of(new CreadorIncidenciaInfraestructura(), new CreadorIncidenciaAplicaciones()));
    }

    /** Chain of Responsibility: N1 → N2 → Supervisor OTI (eslabón terminal). */
    @Bean
    public ManejadorNivel cadenaNiveles() {
        ManejadorNivel primero = new ManejadorN1();
        primero.enlazar(new ManejadorN2()).enlazar(new ManejadorSupervisor());
        return primero;
    }

    /** Observer: primero el historial (clave única) y después los avisos pendientes. */
    @Bean
    public PublicadorEventosSla publicadorEventosSla(ObservadorHistorialSla historial,
                                                     ObservadorNotificacionesSla notificaciones) {
        PublicadorEventosSla publicador = new PublicadorEventosSla();
        publicador.suscribir(historial);
        publicador.suscribir(notificaciones);
        return publicador;
    }
}
