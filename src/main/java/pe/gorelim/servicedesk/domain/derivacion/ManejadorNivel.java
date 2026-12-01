package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Manejador abstracto de la Chain of Responsibility; cada eslabón atiende un nivel o delega. */
public abstract class ManejadorNivel {

    private ManejadorNivel siguiente;

    /** Enlaza el siguiente eslabón y lo devuelve para encadenar la configuración. */
    public ManejadorNivel enlazar(ManejadorNivel siguienteEslabon) {
        this.siguiente = siguienteEslabon;
        return siguienteEslabon;
    }

    public ResultadoDerivacion derivar(NivelSoporte nivel) {
        if (puedeManejar(nivel)) {
            return manejar(nivel);
        }
        if (siguiente == null) {
            throw new IllegalStateException("Cadena de niveles incompleta: ningún eslabón atiende el nivel " + nivel);
        }
        return siguiente.derivar(nivel);
    }

    protected abstract boolean puedeManejar(NivelSoporte nivel);

    protected abstract ResultadoDerivacion manejar(NivelSoporte nivel);
}
