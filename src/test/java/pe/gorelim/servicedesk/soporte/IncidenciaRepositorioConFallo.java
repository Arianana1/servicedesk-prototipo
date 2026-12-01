package pe.gorelim.servicedesk.soporte;

import org.springframework.dao.DataAccessResourceFailureException;
import pe.gorelim.servicedesk.application.puertos.IIncidenciaRepositorio;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.infrastructure.persistencia.IncidenciaJpaRepository;

import java.util.List;
import java.util.Optional;

/** Decorador de pruebas: simula un fallo de la base de datos al guardar la incidencia (antes de escribir). */
public class IncidenciaRepositorioConFallo implements IIncidenciaRepositorio {

    private final IncidenciaJpaRepository real;
    private volatile boolean fallar;

    public IncidenciaRepositorioConFallo(IncidenciaJpaRepository real) {
        this.real = real;
    }

    public void fallar(boolean valor) {
        this.fallar = valor;
    }

    @Override
    public Incidencia save(Incidencia incidencia) {
        if (fallar) {
            throw new DataAccessResourceFailureException("Fallo simulado de la base de datos (incidencia)");
        }
        return real.save(incidencia);
    }

    @Override
    public Optional<Incidencia> findById(Long id) {
        return real.findById(id);
    }

    @Override
    public Optional<Incidencia> findByCodigo(String codigo) {
        return real.findByCodigo(codigo);
    }

    @Override
    public List<Incidencia> findAllByOrderByIdDesc() {
        return real.findAllByOrderByIdDesc();
    }
}
