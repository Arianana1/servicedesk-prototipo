package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.gorelim.servicedesk.domain.modelo.PoliticaSla;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;

import java.util.Optional;

/** Políticas SLA por prioridad (Tabla 4). */
public interface PoliticaSlaJpaRepository extends JpaRepository<PoliticaSla, Long> {

    Optional<PoliticaSla> findByPrioridad(Prioridad prioridad);
}
