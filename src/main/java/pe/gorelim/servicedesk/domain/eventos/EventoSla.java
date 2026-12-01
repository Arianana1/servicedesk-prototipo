package pe.gorelim.servicedesk.domain.eventos;

import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.time.Instant;

/** Evento del control SLA (jerarquía sellada, Figura 19). Cada evento es un record inmutable. */
public sealed interface EventoSla permits EventoAlerta80, EventoEscalamiento, EventoVencimientoFinal {

    Incidencia incidencia();

    /** Ciclo al que pertenece el evento (clave de idempotencia junto con el tipo, ADR-04). */
    CicloSla ciclo();

    Instant instante();

    TipoEvento tipo();
}
