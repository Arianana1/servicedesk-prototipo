package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Eslabón terminal: el Supervisor OTI no tiene un nivel superior. */
public class ManejadorSupervisor extends ManejadorNivel {

    @Override
    protected boolean puedeManejar(NivelSoporte nivel) {
        return nivel == NivelSoporte.SUPERVISOR_OTI;
    }

    @Override
    protected ResultadoDerivacion manejar(NivelSoporte nivel) {
        return ResultadoDerivacion.sinNivelSuperior();
    }
}
