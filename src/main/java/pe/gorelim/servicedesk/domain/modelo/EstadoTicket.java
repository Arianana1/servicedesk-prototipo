package pe.gorelim.servicedesk.domain.modelo;

/** Estados del ciclo de vida de la incidencia (sección 4.4). Solo Resuelta y Cerrada detienen el SLA. */
public enum EstadoTicket {
    ABIERTA(false),
    EN_PROCESO(false),
    ESCALADA(false),
    REABIERTA(false),
    RESUELTA(true),
    CERRADA(true);

    private final boolean detieneSla;

    EstadoTicket(boolean detieneSla) {
        this.detieneSla = detieneSla;
    }

    public boolean detieneSla() {
        return detieneSla;
    }
}
