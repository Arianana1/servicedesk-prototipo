package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.ICatalogoRepositorio;
import pe.gorelim.servicedesk.domain.modelo.AreaInstitucional;
import pe.gorelim.servicedesk.domain.modelo.PoliticaSla;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;
import pe.gorelim.servicedesk.domain.modelo.TipoIncidencia;

import java.util.List;
import java.util.Optional;

/** Adaptador del puerto ICatalogoRepositorio sobre los repositorios de tipos, áreas y políticas. */
@Component
public class CatalogoRepositorioAdapter implements ICatalogoRepositorio {

    private final TipoIncidenciaJpaRepository tipos;
    private final AreaInstitucionalJpaRepository areas;
    private final PoliticaSlaJpaRepository politicas;

    public CatalogoRepositorioAdapter(TipoIncidenciaJpaRepository tipos, AreaInstitucionalJpaRepository areas,
                                      PoliticaSlaJpaRepository politicas) {
        this.tipos = tipos;
        this.areas = areas;
        this.politicas = politicas;
    }

    @Override
    public Optional<TipoIncidencia> buscarTipo(Long id) {
        return tipos.findById(id);
    }

    @Override
    public Optional<AreaInstitucional> buscarArea(Long id) {
        return areas.findById(id);
    }

    @Override
    public Optional<PoliticaSla> politicaPara(Prioridad prioridad) {
        return politicas.findByPrioridad(prioridad);
    }

    @Override
    public List<TipoIncidencia> listarTipos() {
        return tipos.findAll(Sort.by("id"));
    }

    @Override
    public List<AreaInstitucional> listarAreas() {
        return areas.findAll(Sort.by("id"));
    }
}
