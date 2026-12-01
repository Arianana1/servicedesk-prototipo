package pe.gorelim.servicedesk.infrastructure.notificacion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.INotificacionRepositorio;
import pe.gorelim.servicedesk.application.puertos.INotificador;
import pe.gorelim.servicedesk.application.puertos.IReloj;
import pe.gorelim.servicedesk.domain.modelo.EstadoNotificacion;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;

/**
 * Despacha los avisos pendientes fuera de la petición HTTP (RNF01, ADR-02). Cada ejecución hace un
 * intento por aviso; tras {@link Notificacion#MAX_INTENTOS} fallos el aviso queda FALLIDA.
 */
@Component
public class DespachadorNotificaciones {

    private static final Logger log = LoggerFactory.getLogger(DespachadorNotificaciones.class);

    private final INotificacionRepositorio notificaciones;
    private final INotificador notificador;
    private final IReloj reloj;

    public DespachadorNotificaciones(INotificacionRepositorio notificaciones, INotificador notificador, IReloj reloj) {
        this.notificaciones = notificaciones;
        this.notificador = notificador;
        this.reloj = reloj;
    }

    @Scheduled(fixedDelayString = "${servicedesk.despachador.periodo-ms:5000}")
    public void despachar() {
        for (Notificacion notificacion : notificaciones.findByEstadoOrderByIdAsc(EstadoNotificacion.PENDIENTE)) {
            try {
                notificador.enviar(notificacion);
                notificacion.marcarEnviada(reloj.ahora());
            } catch (RuntimeException e) {
                notificacion.registrarFallo(e.getMessage());
                log.warn("Fallo del canal de avisos ({}/{}) para {}: {}", notificacion.getIntentos(),
                        Notificacion.MAX_INTENTOS, notificacion.getDestinatario(), e.getMessage());
            }
            notificaciones.save(notificacion);
        }
    }
}
