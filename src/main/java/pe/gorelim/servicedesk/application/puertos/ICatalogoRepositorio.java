package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.AreaInstitucional;
import pe.gorelim.servicedesk.domain.modelo.PoliticaSla;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;
import pe.gorelim.servicedesk.domain.modelo.TipoIncidencia;

import java.util.List;
import java.util.Optional;

/** Puerto de lectura del catálogo: tipos, áreas y políticas SLA. */
public interface ICatalogoRepositorio {

    Optional<TipoIncidencia> buscarTipo(Long id);

    Optional<AreaInstitucional> buscarArea(Long id);

    Optional<PoliticaSla> politicaPara(Prioridad prioridad);

    List<TipoIncidencia> listarTipos();

    List<AreaInstitucional> listarAreas();
}
