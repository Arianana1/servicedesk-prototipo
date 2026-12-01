package pe.gorelim.servicedesk.domain.eventos;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.time.Instant;

/** Venció el ciclo y la incidencia se escaló al nivel siguiente (CU10). */
public record EventoEscalamiento(
        Long incidenciaId,
        String codigo,
        Long cicloId,
        Instant instante,
        NivelSoporte nivelOrigen,
        String bandejaOrigen,
        NivelSoporte nivelDestino,
        String bandejaDestino,
        Instant venceNuevoCiclo,
        String solicitante) implements EventoSla {

    @Override
    public TipoEvento tipoEvento() {
        return TipoEvento.ESCALAMIENTO;
    }

    @Override
    public String detalle() {
        return "Escalamiento automático por SLA de " + nivelOrigen + " (" + bandejaOrigen + ") a "
                + nivelDestino + " (" + bandejaDestino + ")";
    }
}
