package pe.gorelim.servicedesk.infrastructure.planificador;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Planificador SLA: con retardo fijo (60 s; 15 s en el perfil demo) invoca la API interna
 * IJobsSLA con su token técnico. No accede a la base de datos (Figura 22).
 * Construye su cliente con {@code RestClient.builder()} (defecto D02).
 */
@Component
@EnableScheduling
@ConditionalOnProperty(name = "servicedesk.programacion.habilitada", havingValue = "true", matchIfMissing = true)
public class PlanificadorSla {

    private static final Logger log = LoggerFactory.getLogger(PlanificadorSla.class);

    private final RestClient cliente = RestClient.builder().build();
    private final Environment entorno;
    private final String token;

    public PlanificadorSla(Environment entorno, @Value("${servicedesk.jobs.token}") String token) {
        this.entorno = entorno;
        this.token = token;
    }

    @Scheduled(fixedDelayString = "${servicedesk.planificador.periodo-ms}",
            initialDelayString = "${servicedesk.planificador.retardo-inicial-ms}")
    public void dispararEvaluacion() {
        try {
            evaluarAhora();
        } catch (RestClientException e) {
            log.error("El Planificador SLA no pudo invocar la evaluación: {}", e.getMessage());
        }
    }

    /**
     * Invoca una vez la API interna IJobsSLA y devuelve el resumen JSON. La usan la ejecución
     * programada y el botón «Ejecutar Planificador SLA» del perfil demo.
     */
    public String evaluarAhora() {
        String puerto = entorno.getProperty("local.server.port", entorno.getProperty("server.port", "8080"));
        String resumen = cliente.post()
                .uri("http://localhost:{puerto}/internal/jobs/evaluar-sla", puerto)
                .header("X-Internal-Token", token)
                .retrieve()
                .body(String.class);
        log.info("Ejecución automática del Planificador SLA → {}", resumen);
        return resumen;
    }
}
