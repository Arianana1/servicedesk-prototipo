package pe.gorelim.servicedesk.soporte;

import org.springframework.dao.DataAccessResourceFailureException;
import pe.gorelim.servicedesk.application.puertos.INotificacionRepositorio;
import pe.gorelim.servicedesk.domain.modelo.EstadoNotificacion;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;
import pe.gorelim.servicedesk.infrastructure.persistencia.NotificacionJpaRepository;

import java.util.List;

/** Decorador de pruebas: simula un fallo de la base de datos en la última escritura del registro (aviso). */
public class NotificacionRepositorioConFallo implements INotificacionRepositorio {

    private final NotificacionJpaRepository real;
    private volatile boolean fallar;

    public NotificacionRepositorioConFallo(NotificacionJpaRepository real) {
        this.real = real;
    }

    public void fallar(boolean valor) {
        this.fallar = valor;
    }

    @Override
    public Notificacion save(Notificacion notificacion) {
        if (fallar) {
            throw new DataAccessResourceFailureException("Fallo simulado de la base de datos (aviso)");
        }
        return real.save(notificacion);
    }

    @Override
    public List<Notificacion> findByEstadoOrderByIdAsc(EstadoNotificacion estado) {
        return real.findByEstadoOrderByIdAsc(estado);
    }

    @Override
    public List<Notificacion> findByIncidenciaIdOrderByIdAsc(Long incidenciaId) {
        return real.findByIncidenciaIdOrderByIdAsc(incidenciaId);
    }
}
