package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.gorelim.servicedesk.domain.modelo.TipoIncidencia;

/** Tipos de incidencia del catálogo. */
public interface TipoIncidenciaJpaRepository extends JpaRepository<TipoIncidencia, Long> {
}
