package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.RegistroHistorial;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

/** Puerto del historial: solo anexión y consulta de existencia (RNF06, ADR-04). */
public interface IRegistroHistorialRepositorio {

    RegistroHistorial save(RegistroHistorial registro);

    boolean existsByCicloIdAndTipoEvento(Long cicloId, TipoEvento tipoEvento);
}
