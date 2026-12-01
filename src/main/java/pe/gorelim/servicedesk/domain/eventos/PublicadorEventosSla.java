package pe.gorelim.servicedesk.domain.eventos;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Sujeto del patrón Observer (Figura 19). Notifica a los observadores en orden de suscripción y de
 * forma síncrona, dentro de la transacción del caso de uso que publica (ADR-02).
 */
public class PublicadorEventosSla {

    private final List<IObservadorSla> observadores = new CopyOnWriteArrayList<>();

    public void suscribir(IObservadorSla o) {
        observadores.add(o);
    }

    public void publicar(EventoSla evento) {
        observadores.forEach(o -> o.actualizar(evento));
    }

    public int cantidadObservadores() {
        return observadores.size();
    }
}
