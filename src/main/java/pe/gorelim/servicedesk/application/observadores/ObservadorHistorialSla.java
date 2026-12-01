package pe.gorelim.servicedesk.application.observadores;

import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.IRegistroHistorialRepositorio;
import pe.gorelim.servicedesk.domain.eventos.EventoAlerta80;
import pe.gorelim.servicedesk.domain.eventos.EventoEscalamiento;
import pe.gorelim.servicedesk.domain.eventos.EventoSla;
import pe.gorelim.servicedesk.domain.eventos.EventoVencimientoFinal;
import pe.gorelim.servicedesk.domain.eventos.IObservadorSla;
import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.RegistroHistorial;

/**
 * Registra cada evento SLA en el historial con instante, actor y transición (RF08). La restricción única
 * (ciclo, tipo de evento) impide duplicarlo (ADR-04).
 */
@Component
public class ObservadorHistorialSla implements IObservadorSla {

    /** Actor de los eventos del control SLA: el proceso programado, no una persona. */
    public static final String ACTOR = "PlanificadorSla";

    private final IRegistroHistorialRepositorio historial;

    public ObservadorHistorialSla(IRegistroHistorialRepositorio historial) {
        this.historial = historial;
    }

    @Override
    public void actualizar(EventoSla evento) {
        Incidencia incidencia = evento.incidencia();
        CicloSla ciclo = evento.ciclo();
        RegistroHistorial registro = switch (evento) {
            case EventoAlerta80 alerta -> new RegistroHistorial(incidencia.getId(), ciclo.getId(), alerta.tipo(),
                    incidencia.getEstado(), incidencia.getEstado(), ciclo.getNivel(), ciclo.getNivel(), ACTOR,
                    alerta.instante(), "Alerta SLA: ciclo " + ciclo.getNivel() + " consumido al "
                    + Math.round(alerta.consumo()) + " %");
            case EventoEscalamiento escalamiento -> new RegistroHistorial(incidencia.getId(), ciclo.getId(),
                    escalamiento.tipo(), escalamiento.estadoAnterior(), incidencia.getEstado(), escalamiento.origen(),
                    escalamiento.destino(), ACTOR, escalamiento.instante(), "Escalamiento automático de "
                    + escalamiento.bandejaOrigen() + " a " + incidencia.getBandeja() + " por vencimiento del SLA");
            case EventoVencimientoFinal vencimiento -> new RegistroHistorial(incidencia.getId(), ciclo.getId(),
                    vencimiento.tipo(), incidencia.getEstado(), incidencia.getEstado(), ciclo.getNivel(),
                    ciclo.getNivel(), ACTOR, vencimiento.instante(),
                    "Incumplimiento final: venció el ciclo del Supervisor OTI");
        };
        historial.save(registro);
    }
}
