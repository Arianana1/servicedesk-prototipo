package pe.gorelim.servicedesk.application.puertos;

import java.time.Instant;

/** Fuente del instante actual (permite el reloj de demostración y el reloj controlado de las pruebas). */
public interface IReloj {

    Instant ahora();
}
