package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.gorelim.servicedesk.domain.modelo.Feriado;

/** Feriados del calendario institucional. */
public interface FeriadoJpaRepository extends JpaRepository<Feriado, Long> {
}
