package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.EstadoNotificacion;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;

import java.util.List;

/** Puerto de los avisos pendientes (ADR-02). */
public interface INotificacionRepositorio {

    Notificacion save(Notificacion n);

    List<Notificacion> findByEstadoOrderByIdAsc(EstadoNotificacion estado);

    List<Notificacion> findByIncidenciaIdOrderByIdAsc(Long incidenciaId);
}
