package pe.gorelim.servicedesk.infrastructure.reloj;

import org.springframework.context.annotation.Profile;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;
import pe.gorelim.servicedesk.infrastructure.planificador.PlanificadorSla;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Controles del perfil demo (ubicado en infrastructure.reloj, defecto D06), usados por la barra de
 * simulación del Monitor SLA y por curl:
 * <ul>
 *   <li>GET /demo/reloj — hora del reloj de demostración</li>
 *   <li>POST /demo/reloj?instante=2026-11-23T09:40 (hora de Lima) — fija el reloj</li>
 *   <li>POST /demo/reloj?minutos=N — adelanta el reloj</li>
 *   <li>POST /demo/reloj/siguiente-dia-habil — salta al siguiente día hábil a las 08:00</li>
 *   <li>DELETE /demo/reloj — vuelve al reloj real</li>
 *   <li>POST /demo/planificador/ejecutar — dispara ahora el Planificador SLA (API interna IJobsSLA)</li>
 * </ul>
 */
@RestController
@Profile("demo")
@RequestMapping("/demo")
public class DemoRelojController {

    private final RelojDemo reloj;
    private final ICalendarioHabiles calendario;
    private final PlanificadorSla planificador;

    public DemoRelojController(RelojDemo reloj, ICalendarioHabiles calendario, PlanificadorSla planificador) {
        this.reloj = reloj;
        this.calendario = calendario;
        this.planificador = planificador;
    }

    @GetMapping("/reloj")
    public Map<String, String> consultar() {
        return estado();
    }

    @PostMapping("/reloj")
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

    @PostMapping("/reloj/siguiente-dia-habil")
    public Map<String, String> siguienteDiaHabil() {
        LocalDate manana = LocalDate.ofInstant(reloj.ahora(), FormatoFecha.ZONA_LIMA).plusDays(1);
        reloj.fijar(calendario.siguienteInstanteHabil(manana.atStartOfDay(FormatoFecha.ZONA_LIMA).toInstant()));
        return estado();
    }

    @DeleteMapping("/reloj")
    public Map<String, String> restablecer() {
        reloj.restablecer();
        return estado();
    }

    @PostMapping(path = "/planificador/ejecutar", produces = MediaType.APPLICATION_JSON_VALUE)
    public String ejecutarPlanificador() {
        return planificador.evaluarAhora();
    }

    private Map<String, String> estado() {
        Instant ahora = reloj.ahora();
        return Map.of("ahora", ahora.toString(), "ahoraLima", FormatoFecha.lima(ahora));
    }
}
