package pe.gorelim.servicedesk.application;

/** Resumen de una ejecución del job SLA (respuesta 200 de POST /internal/jobs/evaluar-sla). */
public record ResumenEvaluacion(
        int evaluados,
        int alertas,
        int escalados,
        int vencimientosFinales,
        int ciclosCerrados,
        int errores) {
}
