package pe.gorelim.servicedesk.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import pe.gorelim.servicedesk.application.EvaluarSlaJob;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * IJobsSLA: POST /internal/jobs/evaluar-sla con la cabecera X-Internal-Token (Figura 15):
 * 401 si el token falta o es incorrecto; 200 con el ResumenEvaluacion en caso contrario.
 */
@RestController
public class JobsSlaRestController {

    private final EvaluarSlaJob evaluarSlaJob;
    private final byte[] tokenEsperado;

    public JobsSlaRestController(EvaluarSlaJob evaluarSlaJob, @Value("${servicedesk.jobs.token}") String token) {
        this.evaluarSlaJob = evaluarSlaJob;
        this.tokenEsperado = token.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping(path = "/internal/jobs/evaluar-sla", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> evaluarSla(@RequestHeader(name = "X-Internal-Token", required = false) String token) {
        if (token == null || !MessageDigest.isEqual(tokenEsperado, token.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(evaluarSlaJob.ejecutar());
    }
}
