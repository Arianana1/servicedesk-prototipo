package pe.gorelim.servicedesk.application.puertos;

import pe.gorelim.servicedesk.domain.modelo.Incidencia;

import java.util.Optional;

/** Puerto de persistencia del agregado Incidencia (con sus ciclos y su adjunto en cascada). */
public interface IIncidenciaRepositorio {

    Incidencia save(Incidencia incidencia);

    Optional<Incidencia> findById(Long id);

    Optional<Incidencia> findByCodigo(String codigo);
}
