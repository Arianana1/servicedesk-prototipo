package pe.gorelim.servicedesk.application.puertos;

import java.time.Instant;

/** Genera el código único INC-AAAAMM-NNNN con correlativo mensual. */
public interface IGeneradorCodigo {

    String siguienteCodigo(Instant instante);
}
