package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.CicloSla;

import java.util.List;
import java.util.Optional;

/** Puerto de consulta de ciclos SLA para el job de evaluación. */
public interface ICicloSlaRepositorio {

    Optional<CicloSla> findById(Long id);

    /** Identificadores de los ciclos activos, en orden de creación. */
    List<Long> idsCiclosActivos();
}
