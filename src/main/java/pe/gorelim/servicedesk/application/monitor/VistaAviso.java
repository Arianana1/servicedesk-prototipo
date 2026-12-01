package pe.gorelim.servicedesk.application.monitor;

import pe.gorelim.servicedesk.domain.modelo.EstadoNotificacion;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

/** Aviso simulado (Notificacion) listo para el panel de avisos. */
public record VistaAviso(
        String destinatario,
        TipoEvento tipoEvento,
        String mensaje,
        EstadoNotificacion estado,
        int intentos,
        String creadaLima,
        String ultimoIntentoLima) {
}
