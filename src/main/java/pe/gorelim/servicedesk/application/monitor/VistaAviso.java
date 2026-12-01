package pe.gorelim.servicedesk.application.monitor;

import pe.gorelim.servicedesk.domain.modelo.EstadoNotificacion;

/** Aviso simulado (Notificacion) listo para el panel de avisos. */
public record VistaAviso(
        String destinatario,
        String asunto,
        String mensaje,
        EstadoNotificacion estado,
        int intentos,
        String creadaLima,
        String enviadaLima) {
}
