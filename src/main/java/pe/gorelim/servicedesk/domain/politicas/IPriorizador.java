package pe.gorelim.servicedesk.domain.politicas;

import pe.gorelim.servicedesk.domain.modelo.Criticidad;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;
import pe.gorelim.servicedesk.domain.modelo.Urgencia;

/** Calcula la prioridad de una incidencia (SRP: no la decide la fábrica). */
public interface IPriorizador {

    Prioridad priorizar(Criticidad criticidad, Urgencia urgencia);
}
