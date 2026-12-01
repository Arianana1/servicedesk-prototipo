package pe.gorelim.servicedesk.domain.eventos;

/** Observador de los eventos del control SLA. */
public interface IObservadorSla {

    void actualizar(EventoSla evento);
}
