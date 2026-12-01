package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.RegistroHistorial;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.util.List;

/** Puerto del historial: solo anexión y consultas (RNF06, ADR-04). */
public interface IRegistroHistorialRepositorio {

    RegistroHistorial save(RegistroHistorial r);

    boolean existsByCicloIdAndTipoEvento(Long cicloId, TipoEvento tipoEvento);

    List<RegistroHistorial> findByIncidenciaIdOrderByIdAsc(Long incidenciaId);
}
