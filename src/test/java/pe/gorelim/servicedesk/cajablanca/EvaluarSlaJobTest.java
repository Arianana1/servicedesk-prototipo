package pe.gorelim.servicedesk.cajablanca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.gorelim.servicedesk.application.EscalarSlaUC;
import pe.gorelim.servicedesk.application.EvaluarSlaJob;
import pe.gorelim.servicedesk.application.MonitorearSlaUC;
import pe.gorelim.servicedesk.application.ResultadoEscalamiento;
import pe.gorelim.servicedesk.application.ResumenEvaluacion;
import pe.gorelim.servicedesk.application.puertos.ICicloSlaRepositorio;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Bloque catch de EvaluarSlaJob (táctica «detectar fallos» por ciclo): CB18. */
class EvaluarSlaJobTest {

    private static final Instant AHORA = Instant.parse("2026-11-23T15:00:00Z");

    @Test
    @DisplayName("CB18 EvaluarSlaJob (catch): el segundo de tres ciclos lanza excepción → errores 1; los otros dos se evalúan")
    void cb18() {
        ICicloSlaRepositorio ciclos = mock(ICicloSlaRepositorio.class);
        EscalarSlaUC escalar = mock(EscalarSlaUC.class);
        MonitorearSlaUC monitorear = mock(MonitorearSlaUC.class);
        when(ciclos.idsCiclosActivos()).thenReturn(List.of(1L, 2L, 3L));
        when(escalar.evaluar(1L, AHORA)).thenReturn(ResultadoEscalamiento.SIN_CAMBIO);
        when(escalar.evaluar(2L, AHORA)).thenThrow(new IllegalStateException("Fallo simulado del ciclo 2"));
        when(escalar.evaluar(3L, AHORA)).thenReturn(ResultadoEscalamiento.ESCALADO);
        when(monitorear.evaluar(1L, AHORA)).thenReturn(true);

        ResumenEvaluacion resumen = new EvaluarSlaJob(ciclos, escalar, monitorear, () -> AHORA).ejecutar();

        assertThat(resumen).isEqualTo(new ResumenEvaluacion(3, 1, 1, 0, 0, 1));
        verify(escalar).evaluar(3L, AHORA);
    }
}
