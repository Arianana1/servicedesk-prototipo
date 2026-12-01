package pe.gorelim.servicedesk.infrastructure.reloj;

import org.springframework.context.annotation.Profile;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.gorelim.servicedesk.application.FormatoFecha;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Control del reloj de demostración (solo perfil demo; ubicado en infrastructure.reloj, defecto D06).
 * GET /demo/reloj consulta la hora; POST /demo/reloj?instante=2026-11-23T09:40 (hora de Lima) la fija
 * y POST /demo/reloj?minutos=N la adelanta; DELETE /demo/reloj vuelve al reloj real.
 */
@RestController
@Profile("demo")
@RequestMapping("/demo/reloj")
public class DemoRelojController {

    private final RelojDemo reloj;

    public DemoRelojController(RelojDemo reloj) {
        this.reloj = reloj;
    }

    @GetMapping
    public Map<String, String> consultar() {
        return estado();
    }

    @PostMapping
    public Map<String, String> ajustar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime instante,
            @RequestParam(required = false) Long minutos) {
        if (instante != null) {
            reloj.fijar(instante.atZone(FormatoFecha.ZONA_LIMA).toInstant());
        }
        if (minutos != null) {
            reloj.adelantar(Duration.ofMinutes(minutos));
        }
        return estado();
    }

    @DeleteMapping
    public Map<String, String> restablecer() {
        reloj.restablecer();
        return estado();
    }

    private Map<String, String> estado() {
        Instant ahora = reloj.ahora();
        return Map.of("ahora", ahora.toString(), "ahoraLima", FormatoFecha.lima(ahora));
    }
}
