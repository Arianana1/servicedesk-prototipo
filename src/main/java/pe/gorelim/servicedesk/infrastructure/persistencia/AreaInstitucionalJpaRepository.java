package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.gorelim.servicedesk.domain.modelo.AreaInstitucional;

/** Áreas institucionales del catálogo. */
public interface AreaInstitucionalJpaRepository extends JpaRepository<AreaInstitucional, Long> {
}
