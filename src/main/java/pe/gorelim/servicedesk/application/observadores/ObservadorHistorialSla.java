package pe.gorelim.servicedesk.application.observadores;

import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.IRegistroHistorialRepositorio;
import pe.gorelim.servicedesk.domain.eventos.EventoSla;
import pe.gorelim.servicedesk.domain.eventos.IObservadorSla;
import pe.gorelim.servicedesk.domain.modelo.RegistroHistorial;

/** Registra cada evento SLA en el historial; la restricción única impide duplicarlo (ADR-04). */
@Component
public class ObservadorHistorialSla implements IObservadorSla {

    private final IRegistroHistorialRepositorio historial;

    public ObservadorHistorialSla(IRegistroHistorialRepositorio historial) {
        this.historial = historial;
    }

    @Override
    public void notificar(EventoSla evento) {
        historial.save(new RegistroHistorial(evento.incidenciaId(), evento.cicloId(), evento.tipoEvento(),
                evento.instante(), evento.detalle()));
    }
}
