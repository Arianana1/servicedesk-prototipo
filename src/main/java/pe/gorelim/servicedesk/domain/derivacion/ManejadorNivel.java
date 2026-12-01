package pe.gorelim.servicedesk.domain.derivacion;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

/** Manejador abstracto de la Chain of Responsibility (Figura 20); cada eslabón atiende un nivel o delega. */
public abstract class ManejadorNivel {

    private ManejadorNivel siguiente;

    /** Enlaza el siguiente eslabón y lo devuelve para encadenar la configuración: n1.enlazar(n2).enlazar(sup). */
    public ManejadorNivel enlazar(ManejadorNivel siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    /** {leaf}: si puede manejar el nivel, resuelve; si no, delega; sin sucesor, la cadena está incompleta (CB13). */
    public final ResultadoDerivacion derivar(NivelSoporte nivelVigente) {
        if (puedeManejar(nivelVigente)) {
            return resolver();
        }
        if (siguiente == null) {
            throw new IllegalStateException("Cadena de niveles incompleta: ningún eslabón atiende el nivel " + nivelVigente);
        }
        return siguiente.derivar(nivelVigente);
    }

    protected abstract boolean puedeManejar(NivelSoporte nivelVigente);

    protected abstract ResultadoDerivacion resolver();
}
