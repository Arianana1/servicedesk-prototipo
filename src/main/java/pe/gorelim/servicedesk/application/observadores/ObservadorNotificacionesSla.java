package pe.gorelim.servicedesk.application.observadores;

import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.puertos.INotificacionRepositorio;
import pe.gorelim.servicedesk.domain.eventos.EventoAlerta80;
import pe.gorelim.servicedesk.domain.eventos.EventoEscalamiento;
import pe.gorelim.servicedesk.domain.eventos.EventoSla;
import pe.gorelim.servicedesk.domain.eventos.EventoVencimientoFinal;
import pe.gorelim.servicedesk.domain.eventos.IObservadorSla;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;

import java.util.List;
import java.util.Locale;

/**
 * Registra los avisos pendientes de cada evento SLA en la misma transacción (ADR-02):
 * alerta → bandeja responsable y Supervisor OTI; escalamiento → grupo destino, grupo de origen,
 * Supervisor OTI y usuario; vencimiento final → Supervisor OTI.
 */
@Component
public class ObservadorNotificacionesSla implements IObservadorSla {

    private static final String SUPERVISOR = NivelSoporte.BANDEJA_SUPERVISOR;

    private final INotificacionRepositorio notificaciones;

    public ObservadorNotificacionesSla(INotificacionRepositorio notificaciones) {
        this.notificaciones = notificaciones;
    }

    @Override
    public void notificar(EventoSla evento) {
        switch (evento) {
            case EventoAlerta80 alerta -> avisar(alerta, List.of(alerta.bandeja(), SUPERVISOR),
                    "[" + alerta.codigo() + "] Alerta SLA",
                    String.format(Locale.ROOT, "La incidencia %s consumió el %.1f %% del plazo del ciclo %s. Vence: %s.",
                            alerta.codigo(), alerta.consumo(), alerta.nivel(), FormatoFecha.lima(alerta.venceEn())));
            case EventoEscalamiento escalamiento -> avisar(escalamiento,
                    List.of(escalamiento.bandejaDestino(), escalamiento.bandejaOrigen(), SUPERVISOR,
                            escalamiento.solicitante()),
                    "[" + escalamiento.codigo() + "] Escalamiento a " + escalamiento.nivelDestino(),
                    "La incidencia " + escalamiento.codigo() + " se escaló automáticamente de "
                            + escalamiento.bandejaOrigen() + " a " + escalamiento.bandejaDestino()
                            + ". Nuevo vencimiento: " + FormatoFecha.lima(escalamiento.venceNuevoCiclo()) + ".");
            case EventoVencimientoFinal vencimiento -> avisar(vencimiento, List.of(SUPERVISOR),
                    "[" + vencimiento.codigo() + "] Incumplimiento final del SLA",
                    "Venció el ciclo del Supervisor OTI de la incidencia " + vencimiento.codigo()
                            + " (vencimiento: " + FormatoFecha.lima(vencimiento.vencimiento()) + ").");
        }
    }

    private void avisar(EventoSla evento, List<String> destinatarios, String asunto, String mensaje) {
        destinatarios.stream().distinct().forEach(destinatario -> notificaciones.save(
                new Notificacion(evento.incidenciaId(), destinatario, asunto, mensaje, evento.instante())));
    }
}
