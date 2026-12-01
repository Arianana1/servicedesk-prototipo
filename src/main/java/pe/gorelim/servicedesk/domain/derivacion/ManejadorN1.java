package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Atiende N1: escala a N2. */
public class ManejadorN1 extends ManejadorNivel {

    @Override
    protected boolean puedeManejar(NivelSoporte nivelVigente) {
        return nivelVigente == NivelSoporte.N1;
    }

    @Override
    protected ResultadoDerivacion resolver() {
        return ResultadoDerivacion.escalarA(NivelSoporte.N2);
    }
}
