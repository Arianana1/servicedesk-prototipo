package pe.gorelim.servicedesk.domain.eventos;

import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.EstadoTicket;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.time.Instant;

/** Venció el ciclo y la incidencia se escaló al nivel siguiente con un ciclo nuevo (CU10). */
public record EventoEscalamiento(
        Incidencia incidencia,
        CicloSla ciclo,
        Instant instante,
        CicloSla cicloNuevo,
        NivelSoporte origen,
        NivelSoporte destino,
        String bandejaOrigen,
        EstadoTicket estadoAnterior) implements EventoSla {

    @Override
    public TipoEvento tipo() {
        return TipoEvento.ESCALAMIENTO;
    }
}
