package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Eslabón N1: deriva al Técnico N2. */
public class ManejadorN1 extends ManejadorNivel {

    @Override
    protected boolean puedeManejar(NivelSoporte nivel) {
        return nivel == NivelSoporte.N1;
    }

    @Override
    protected ResultadoDerivacion manejar(NivelSoporte nivel) {
        return ResultadoDerivacion.hacia(NivelSoporte.N2);
    }
}
