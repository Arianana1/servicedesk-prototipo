package pe.gorelim.servicedesk.application.monitor;

import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.EstadoCiclo;

/**
 * Situación visual del ciclo SLA vigente en el Monitor SLA:
 * en plazo (&lt; umbral), en alerta (≥ umbral, regla CU09), vencido (≥ 100 %, pendiente de CU10),
 * incumplido (vencimiento final de CU10) o detenido (incidencia resuelta o cerrada).
 */
public enum SemaforoSla {
    EN_PLAZO,
    EN_ALERTA,
    VENCIDO,
    INCUMPLIDO,
    DETENIDO;

    public static SemaforoSla clasificar(CicloSla ciclo, boolean detieneSla, double consumo, double umbral) {
        if (detieneSla) {
            return DETENIDO;
        }
        if (ciclo.getEstado() == EstadoCiclo.VENCIDO_FINAL) {
            return INCUMPLIDO;
        }
        if (consumo >= 100.0) {
            return VENCIDO;
        }
        return consumo >= umbral ? EN_ALERTA : EN_PLAZO;
    }
}
