package pe.gorelim.servicedesk.domain.eventos;

import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.time.Instant;

/** Evento del control SLA (jerarquía cerrada: alerta, escalamiento y vencimiento final). */
public sealed interface EventoSla permits EventoAlerta80, EventoEscalamiento, EventoVencimientoFinal {

    Long incidenciaId();

    String codigo();

    /** Ciclo al que pertenece el evento (clave de idempotencia junto con el tipo). */
    Long cicloId();

    Instant instante();

    TipoEvento tipoEvento();

    /** Descripción breve para el historial. */
    String detalle();
}
