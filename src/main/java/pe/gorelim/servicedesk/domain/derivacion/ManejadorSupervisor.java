package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Eslabón terminal: el Supervisor OTI no tiene nivel superior (CU10 FA3). */
public class ManejadorSupervisor extends ManejadorNivel {

    @Override
    protected boolean puedeManejar(NivelSoporte nivelVigente) {
        return nivelVigente == NivelSoporte.SUPERVISOR_OTI;
    }

    @Override
    protected ResultadoDerivacion resolver() {
        return ResultadoDerivacion.terminal();
    }
}
