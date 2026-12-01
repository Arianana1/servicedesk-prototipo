package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Atiende N2: escala al Supervisor OTI. */
public class ManejadorN2 extends ManejadorNivel {

    @Override
    protected boolean puedeManejar(NivelSoporte nivelVigente) {
        return nivelVigente == NivelSoporte.N2;
    }

    @Override
    protected ResultadoDerivacion resolver() {
        return ResultadoDerivacion.escalarA(NivelSoporte.SUPERVISOR_OTI);
    }
}
