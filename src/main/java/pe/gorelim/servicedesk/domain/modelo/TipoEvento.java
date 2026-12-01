package pe.gorelim.servicedesk.domain.modelo;

/** Eventos que se registran en el historial (una sola vez por ciclo y tipo, ADR-04). */
public enum TipoEvento {
    CREACION,
    ALERTA_80,
    ESCALAMIENTO,
    VENCIMIENTO_FINAL
}
