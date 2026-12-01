package pe.gorelim.servicedesk.soporte;

import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.puertos.IReloj;

import java.time.Instant;
import java.time.LocalDateTime;

/** Reloj controlado de las pruebas: devuelve exactamente el instante fijado. */
public class RelojPrueba implements IReloj {

    private volatile Instant ahora = Instant.parse("2026-11-23T13:00:00Z");

    @Override
    public Instant ahora() {
        return ahora;
    }

    public void fijar(Instant instante) {
        this.ahora = instante;
    }

    /** Fija la hora indicada en hora de Lima. */
    public void fijarLima(LocalDateTime horaLima) {
        this.ahora = horaLima.atZone(FormatoFecha.ZONA_LIMA).toInstant();
    }
}
