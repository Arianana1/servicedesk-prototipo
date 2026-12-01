package pe.gorelim.servicedesk.domain.eventos;

import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.time.Instant;

/** Venció el ciclo del último nivel (Supervisor OTI): incumplimiento final (FA3 de CU10). */
public record EventoVencimientoFinal(
        Long incidenciaId,
        String codigo,
        Long cicloId,
        Instant instante,
        String bandeja,
        Instant vencimiento) implements EventoSla {

    @Override
    public TipoEvento tipoEvento() {
        return TipoEvento.VENCIMIENTO_FINAL;
    }

    @Override
    public String detalle() {
        return "Incumplimiento final del SLA: venció el ciclo del Supervisor OTI";
    }
}
