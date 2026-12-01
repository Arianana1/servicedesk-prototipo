package pe.gorelim.servicedesk.domain.modelo;

/** Estados de un ciclo SLA: activo, cerrado por resolución, vencido (escalado) o incumplido (vencimiento final). */
public enum EstadoCiclo {
    ACTIVO,
    CERRADO,
    VENCIDO,
    INCUMPLIDO
}
