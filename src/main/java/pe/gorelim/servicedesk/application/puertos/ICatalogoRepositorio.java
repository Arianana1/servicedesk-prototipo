package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.AreaInstitucional;
import pe.gorelim.servicedesk.domain.modelo.PoliticaSla;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;
import pe.gorelim.servicedesk.domain.modelo.TipoIncidencia;

import java.util.List;
import java.util.Optional;

/** Puerto de lectura del catálogo: tipos, áreas y políticas SLA. */
public interface ICatalogoRepositorio {

    Optional<TipoIncidencia> tipo(Long id);

    Optional<AreaInstitucional> area(Long id);

    /** Política SLA de la prioridad (las cuatro políticas forman parte de los datos semilla). */
    PoliticaSla politica(Prioridad prioridad);

    List<TipoIncidencia> tipos();

    List<AreaInstitucional> areas();
}
