package pe.gorelim.servicedesk.domain.eventos;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.time.Instant;

/** El consumo del ciclo alcanzó el umbral de la política (regla CU09). */
public record EventoAlerta80(
        Long incidenciaId,
        String codigo,
        Long cicloId,
        Instant instante,
        NivelSoporte nivel,
        String bandeja,
        double consumo,
        Instant venceEn) implements EventoSla {

    @Override
    public TipoEvento tipoEvento() {
        return TipoEvento.ALERTA_80;
    }

    @Override
    public String detalle() {
        return String.format(java.util.Locale.ROOT, "Alerta SLA: ciclo %s consumido al %.1f %% (bandeja %s)",
                nivel, consumo, bandeja);
    }
}
