package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.repository.Repository;
import pe.gorelim.servicedesk.application.puertos.IRegistroHistorialRepositorio;
import pe.gorelim.servicedesk.domain.modelo.RegistroHistorial;

/**
 * Historial de solo anexión (RNF06): extiende {@link Repository} y no {@code CrudRepository},
 * por lo que no ofrece operaciones de modificación ni de borrado.
 */
public interface RegistroHistorialJpaRepository extends Repository<RegistroHistorial, Long>, IRegistroHistorialRepositorio {
}
