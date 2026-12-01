package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.EstadoNotificacion;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;

import java.util.List;

/** Puerto de los avisos pendientes (ADR-02). */
public interface INotificacionRepositorio {

    Notificacion save(Notificacion notificacion);

    List<Notificacion> findByEstadoOrderByIdAsc(EstadoNotificacion estado);

    /** Avisos de una incidencia en orden de creación (lectura para el Monitor SLA). */
    List<Notificacion> findByIncidenciaIdOrderByIdAsc(Long incidenciaId);
}
