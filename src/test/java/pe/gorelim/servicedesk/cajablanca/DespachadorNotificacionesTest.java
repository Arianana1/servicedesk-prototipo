package pe.gorelim.servicedesk.cajablanca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.gorelim.servicedesk.application.puertos.INotificacionRepositorio;
import pe.gorelim.servicedesk.application.puertos.INotificador;
import pe.gorelim.servicedesk.domain.modelo.EstadoNotificacion;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;
import pe.gorelim.servicedesk.infrastructure.notificacion.DespachadorNotificaciones;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Reintentos del despachador de avisos (ADR-02, FE4): CB16 y CB17. */
class DespachadorNotificacionesTest {

    private static final Instant AHORA = Instant.parse("2026-11-23T13:05:00Z");

    /** Repositorio en memoria que respeta el contrato del puerto. */
    private static final class RepositorioEnMemoria implements INotificacionRepositorio {
        private final List<Notificacion> datos = new ArrayList<>();

        @Override
        public Notificacion save(Notificacion notificacion) {
            if (!datos.contains(notificacion)) {
                datos.add(notificacion);
            }
            return notificacion;
        }

        @Override
        public List<Notificacion> findByEstadoOrderByIdAsc(EstadoNotificacion estado) {
            return datos.stream().filter(n -> n.getEstado() == estado).toList();
        }

        @Override
        public List<Notificacion> findByIncidenciaIdOrderByIdAsc(Long incidenciaId) {
            return datos.stream().filter(n -> incidenciaId.equals(n.getIncidenciaId())).toList();
        }
    }

    private static Notificacion avisoPendiente() {
        return new Notificacion(1L, "INC-202611-0001", TipoEvento.CREACION, "N1-INFRAESTRUCTURA",
                "Nueva incidencia INC-202611-0001 (CRITICA), vence 23/11/2026 10:00 (hora de Lima)", AHORA);
    }

    @Test
    @DisplayName("CB16 DespachadorNotificaciones (fallo): canal caído en 3 ejecuciones → FALLIDA tras 3 intentos")
    void cb16() {
        RepositorioEnMemoria repositorio = new RepositorioEnMemoria();
        Notificacion aviso = repositorio.save(avisoPendiente());
        INotificador canalCaido = n -> {
            throw new IllegalStateException("Canal de avisos no disponible");
        };
        DespachadorNotificaciones despachador = new DespachadorNotificaciones(repositorio, canalCaido, () -> AHORA);

        despachador.despachar();
        assertThat(aviso.getEstado()).isEqualTo(EstadoNotificacion.PENDIENTE);
        despachador.despachar();
        despachador.despachar();

        assertThat(aviso.getEstado()).isEqualTo(EstadoNotificacion.FALLIDA);
        assertThat(aviso.getIntentos()).isEqualTo(Notificacion.MAX_INTENTOS);
        assertThat(aviso.getUltimoIntento()).isEqualTo(AHORA);
        despachador.despachar();
        assertThat(aviso.getIntentos()).isEqualTo(3);
    }

    @Test
    @DisplayName("CB17 DespachadorNotificaciones (éxito): canal disponible → ENVIADA en el primer intento")
    void cb17() {
        RepositorioEnMemoria repositorio = new RepositorioEnMemoria();
        Notificacion aviso = repositorio.save(avisoPendiente());
        List<Notificacion> entregados = new ArrayList<>();
        DespachadorNotificaciones despachador = new DespachadorNotificaciones(repositorio, entregados::add, () -> AHORA);

        despachador.despachar();

        assertThat(aviso.getEstado()).isEqualTo(EstadoNotificacion.ENVIADA);
        assertThat(aviso.getIntentos()).isEqualTo(1);
        assertThat(aviso.getUltimoIntento()).isEqualTo(AHORA);
        assertThat(entregados).containsExactly(aviso);
    }
}
