package pe.gorelim.servicedesk.application;

/** Resultado de evaluar un ciclo en {@link EscalarSlaUC#evaluar}. */
public enum ResultadoEscalamiento {
    SIN_CAMBIO,
    CICLO_CERRADO,
    ESCALADO,
    VENCIMIENTO_FINAL
}
