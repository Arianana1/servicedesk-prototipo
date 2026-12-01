package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.repository.Repository;
import pe.gorelim.servicedesk.application.puertos.INotificacionRepositorio;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;

/** Implementación Spring Data del puerto INotificacionRepositorio. */
public interface NotificacionJpaRepository extends Repository<Notificacion, Long>, INotificacionRepositorio {
}
