package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

import java.util.Optional;

/** Resultado de la cadena de niveles: el nivel destino y su bandeja, o un resultado terminal. */
public record ResultadoDerivacion(NivelSoporte destino, String bandejaDestino) {

    /** Escala al nivel indicado; la bandeja de N2 y del Supervisor OTI lleva el nombre del nivel. */
    public static ResultadoDerivacion escalarA(NivelSoporte destino) {
        return new ResultadoDerivacion(destino, destino.name());
    }

    /** Sin nivel superior (eslabón terminal). */
    public static ResultadoDerivacion terminal() {
        return new ResultadoDerivacion(null, null);
    }

    public boolean esTerminal() {
        return destino == null;
    }

    public Optional<NivelSoporte> nivelDestino() {
        return Optional.ofNullable(destino);
    }
}
