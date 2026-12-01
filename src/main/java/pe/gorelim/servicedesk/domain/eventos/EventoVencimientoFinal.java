package pe.gorelim.servicedesk.domain.eventos;

import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.time.Instant;

/** Venció el ciclo del Supervisor OTI: incumplimiento final (CU10 FA3). */
public record EventoVencimientoFinal(Incidencia incidencia, CicloSla ciclo, Instant instante) implements EventoSla {

    @Override
    public TipoEvento tipo() {
        return TipoEvento.VENCIMIENTO_FINAL;
    }
}
