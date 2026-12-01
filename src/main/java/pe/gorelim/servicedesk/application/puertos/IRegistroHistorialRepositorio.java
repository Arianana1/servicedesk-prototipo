package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.RegistroHistorial;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.util.List;

/** Puerto del historial: solo anexión y consulta de existencia (RNF06, ADR-04). */
public interface IRegistroHistorialRepositorio {

    RegistroHistorial save(RegistroHistorial registro);

    boolean existsByCicloIdAndTipoEvento(Long cicloId, TipoEvento tipoEvento);

    /** Trazabilidad de una incidencia en orden cronológico (lectura para el Monitor SLA). */
    List<RegistroHistorial> findByIncidenciaIdOrderByIdAsc(Long incidenciaId);
}
