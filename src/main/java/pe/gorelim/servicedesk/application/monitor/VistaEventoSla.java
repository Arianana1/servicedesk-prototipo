package pe.gorelim.servicedesk.application.monitor;

import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

/** Evento del historial (RegistroHistorial) listo para la línea de tiempo. */
public record VistaEventoSla(TipoEvento tipoEvento, String instanteLima, String detalle, NivelSoporte nivelCiclo,
                             String actor) {
}
