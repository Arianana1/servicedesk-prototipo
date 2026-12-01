package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Eslabón N2: deriva al Supervisor OTI. */
public class ManejadorN2 extends ManejadorNivel {

    @Override
    protected boolean puedeManejar(NivelSoporte nivel) {
        return nivel == NivelSoporte.N2;
    }

    @Override
    protected ResultadoDerivacion manejar(NivelSoporte nivel) {
        return ResultadoDerivacion.hacia(NivelSoporte.SUPERVISOR_OTI);
    }
}
