package pe.gorelim.servicedesk.domain.modelo;

/** Estado de entrega de un aviso (ADR-02: pendiente en la transacción y despacho posterior). */
public enum EstadoNotificacion {
    PENDIENTE,
    ENVIADA,
    FALLIDA
}
