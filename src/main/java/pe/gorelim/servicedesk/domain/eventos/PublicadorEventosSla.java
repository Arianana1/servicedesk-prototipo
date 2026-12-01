package pe.gorelim.servicedesk.domain.eventos;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Sujeto del patrón Observer. Notifica a los observadores en orden de suscripción y de forma
 * síncrona, dentro de la transacción del caso de uso que publica (ADR-02).
 */
public class PublicadorEventosSla {

    private final List<IObservadorSla> observadores = new CopyOnWriteArrayList<>();

    public void suscribir(IObservadorSla observador) {
        observadores.add(observador);
    }

    public void desuscribir(IObservadorSla observador) {
        observadores.remove(observador);
    }

    public void publicar(EventoSla evento) {
        observadores.forEach(observador -> observador.notificar(evento));
    }
}
