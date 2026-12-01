package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import pe.gorelim.servicedesk.application.puertos.ICicloSlaRepositorio;
import pe.gorelim.servicedesk.domain.modelo.CicloSla;

import java.util.List;

/** Implementación Spring Data del puerto ICicloSlaRepositorio. */
public interface CicloSlaJpaRepository extends Repository<CicloSla, Long>, ICicloSlaRepositorio {

    @Override
    @Query("select c.id from CicloSla c where c.estado = pe.gorelim.servicedesk.domain.modelo.EstadoCiclo.ACTIVO order by c.id")
    List<Long> idsCiclosActivos();
}
