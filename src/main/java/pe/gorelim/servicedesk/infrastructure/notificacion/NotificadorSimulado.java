package pe.gorelim.servicedesk.infrastructure.notificacion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.INotificador;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;

/** Canal simulado: el aviso se registra en el log de la aplicación (sin SMTP real). */
@Component
public class NotificadorSimulado implements INotificador {

    private static final Logger log = LoggerFactory.getLogger(NotificadorSimulado.class);

    @Override
    public void enviar(Notificacion notificacion) {
        log.info("[AVISO] para {} | {} | {}", notificacion.getDestinatario(), notificacion.getTipoEvento(),
                notificacion.getMensaje());
    }
}
