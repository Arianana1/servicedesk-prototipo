package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.repository.Repository;
import pe.gorelim.servicedesk.application.puertos.IIncidenciaRepositorio;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;

/** Implementación Spring Data del puerto IIncidenciaRepositorio (archivo propio, defecto D01). */
public interface IncidenciaJpaRepository extends Repository<Incidencia, Long>, IIncidenciaRepositorio {
}
