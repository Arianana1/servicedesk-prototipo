package pe.gorelim.servicedesk.api;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.gorelim.servicedesk.application.EvaluarSlaJob;
import pe.gorelim.servicedesk.application.ResumenEvaluacion;

/**
 * IJobsSLA: POST /internal/jobs/evaluar-sla → 200 con el resumen. El token técnico
 * (cabecera X-Internal-Token) lo verifica Spring Security antes de llegar aquí (401 si es inválido).
 */
@RestController
public class JobsSlaRestController {

    private final EvaluarSlaJob evaluarSlaJob;

    public JobsSlaRestController(EvaluarSlaJob evaluarSlaJob) {
        this.evaluarSlaJob = evaluarSlaJob;
    }

    @PostMapping(path = "/internal/jobs/evaluar-sla", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResumenEvaluacion evaluarSla() {
        return evaluarSlaJob.ejecutar();
    }
}
