package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.Notificacion;

/** Canal de entrega de avisos; lanza una excepción si el canal no está disponible. */
public interface INotificador {

    void enviar(Notificacion notificacion);
}
