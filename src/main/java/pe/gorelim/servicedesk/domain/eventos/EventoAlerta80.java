package pe.gorelim.servicedesk.domain.eventos;

import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.time.Instant;

/** El consumo del ciclo alcanzó el porcentaje de alerta de la política (regla CU09). */
public record EventoAlerta80(Incidencia incidencia, CicloSla ciclo, Instant instante, double consumo) implements EventoSla {

    @Override
    public TipoEvento tipo() {
        return TipoEvento.ALERTA_80;
    }
}
