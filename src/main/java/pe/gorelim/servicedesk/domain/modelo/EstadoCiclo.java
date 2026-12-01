package pe.gorelim.servicedesk.domain.modelo;

/** Estados de un ciclo SLA: activo, cerrado por resolución, vencido (escalado) o vencido en el último nivel. */
public enum EstadoCiclo {
    ACTIVO,
    CERRADO,
    VENCIDO,
    VENCIDO_FINAL
}
