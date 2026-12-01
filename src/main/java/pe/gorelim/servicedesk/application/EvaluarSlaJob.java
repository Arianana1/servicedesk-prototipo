package pe.gorelim.servicedesk.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pe.gorelim.servicedesk.application.puertos.ICicloSlaRepositorio;
import pe.gorelim.servicedesk.application.puertos.IReloj;

import java.time.Instant;
import java.util.List;

/**
 * Evaluación periódica del SLA (invocada por POST /internal/jobs/evaluar-sla). Recorre los ciclos
 * activos; cada uno se evalúa en su propia transacción y un error aislado no detiene el lote (CB18).
 */
@Service
public class EvaluarSlaJob {

    private static final Logger log = LoggerFactory.getLogger(EvaluarSlaJob.class);

    private final ICicloSlaRepositorio ciclos;
    private final EscalarSlaUC escalar;
    private final MonitorearSlaUC monitorear;
    private final IReloj reloj;

    public EvaluarSlaJob(ICicloSlaRepositorio ciclos, EscalarSlaUC escalar, MonitorearSlaUC monitorear, IReloj reloj) {
        this.ciclos = ciclos;
        this.escalar = escalar;
        this.monitorear = monitorear;
        this.reloj = reloj;
    }

    public ResumenEvaluacion ejecutar() {
        Instant ahora = reloj.ahora();
        List<Long> activos = ciclos.idsCiclosActivos();
        int alertas = 0;
        int escalados = 0;
        int finales = 0;
        int cerrados = 0;
        int errores = 0;
        for (Long cicloId : activos) {
            try {
                switch (escalar.evaluar(cicloId, ahora)) {
                    case SIN_CAMBIO -> alertas += monitorear.evaluar(cicloId, ahora) ? 1 : 0;
                    case CICLO_CERRADO -> cerrados++;
                    case ESCALADO -> escalados++;
                    case VENCIMIENTO_FINAL -> finales++;
                }
            } catch (RuntimeException e) {
                errores++;
                log.error("Error al evaluar el ciclo SLA {}; se reintentará en la siguiente ejecución: {}",
                        cicloId, e.getMessage());
            }
        }
        ResumenEvaluacion resumen = new ResumenEvaluacion(activos.size(), alertas, escalados, finales, cerrados, errores);
        log.info("Evaluación SLA a las {}: {}", FormatoFecha.lima(ahora), resumen);
        return resumen;
    }
}
