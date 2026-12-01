package pe.gorelim.servicedesk.application.observadores;

import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.puertos.INotificacionRepositorio;
import pe.gorelim.servicedesk.domain.eventos.EventoAlerta80;
import pe.gorelim.servicedesk.domain.eventos.EventoEscalamiento;
import pe.gorelim.servicedesk.domain.eventos.EventoSla;
import pe.gorelim.servicedesk.domain.eventos.EventoVencimientoFinal;
import pe.gorelim.servicedesk.domain.eventos.IObservadorSla;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;

import java.util.List;

/**
 * Registra avisos PENDIENTES según el evento (ADR-02): alerta → bandeja vigente y Supervisor OTI;
 * escalamiento → bandeja vigente, bandeja de origen, Supervisor OTI y usuario que registró;
 * vencimiento final → Supervisor OTI. DespachadorNotificaciones los envía después del commit.
 */
@Component
public class ObservadorNotificacionesSla implements IObservadorSla {

    public static final String SUPERVISOR = "SUPERVISOR_OTI";

    private final INotificacionRepositorio notificaciones;

    public ObservadorNotificacionesSla(INotificacionRepositorio notificaciones) {
        this.notificaciones = notificaciones;
    }

    @Override
    public void actualizar(EventoSla evento) {
        Incidencia incidencia = evento.incidencia();
        String codigo = incidencia.getCodigo();
        switch (evento) {
            case EventoAlerta80 alerta -> avisar(evento, List.of(incidencia.getBandeja(), SUPERVISOR),
                    "Alerta SLA: " + codigo + " consumió " + Math.round(alerta.consumo()) + " % del ciclo "
                            + alerta.ciclo().getNivel() + "; vence " + FormatoFecha.lima(alerta.ciclo().getVencimiento())
                            + " (hora de Lima)");
            case EventoEscalamiento escalamiento -> avisar(evento,
                    List.of(incidencia.getBandeja(), escalamiento.bandejaOrigen(), SUPERVISOR, incidencia.getRegistradoPor()),
                    codigo + " escaló de " + escalamiento.origen() + " a " + escalamiento.destino()
                            + " por vencimiento del SLA; nuevo plazo hasta "
                            + FormatoFecha.lima(escalamiento.cicloNuevo().getVencimiento()) + " (hora de Lima)");
            case EventoVencimientoFinal vencimiento -> avisar(evento, List.of(SUPERVISOR),
                    codigo + " incumplió el SLA en el último nivel; el ciclo del Supervisor OTI venció "
                            + FormatoFecha.lima(vencimiento.ciclo().getVencimiento()) + " (hora de Lima)");
        }
    }

    private void avisar(EventoSla evento, List<String> destinatarios, String mensaje) {
        Incidencia incidencia = evento.incidencia();
        destinatarios.stream().distinct().forEach(destinatario -> notificaciones.save(new Notificacion(
                incidencia.getId(), incidencia.getCodigo(), evento.tipo(), destinatario, mensaje, evento.instante())));
    }
}
