package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Resultado de la cadena de niveles: el nivel destino o un resultado terminal (sin nivel superior). */
public record ResultadoDerivacion(NivelSoporte destino, boolean terminal) {

    public static ResultadoDerivacion hacia(NivelSoporte destino) {
        return new ResultadoDerivacion(destino, false);
    }

    public static ResultadoDerivacion sinNivelSuperior() {
        return new ResultadoDerivacion(null, true);
    }

    public boolean esTerminal() {
        return terminal;
    }
}
