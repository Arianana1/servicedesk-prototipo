package pe.gorelim.servicedesk.cajablanca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import pe.gorelim.servicedesk.application.EscalarSlaUC;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.MonitorearSlaUC;
import pe.gorelim.servicedesk.soporte.PruebaIntegracion;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Decisiones de MonitorearSlaUC (regla CU09): M1 ciclo inactivo o incidencia que detiene el SLA,
 * M2 intervalo del consumo, M3 alerta ya registrada. CB08–CB12, CB19 y CB20.
 * Ticket Crítico (120 min) registrado el lunes 08:00.
 */
class MonitorearSlaUCTest extends PruebaIntegracion {

    @Autowired
    private MonitorearSlaUC monitorear;
    @Autowired
    private EscalarSlaUC escalar;

    private static Instant lima(LocalDateTime hora) {
        return hora.atZone(FormatoFecha.ZONA_LIMA).toInstant();
    }

    @Test
    @DisplayName("CB08 Monitorear M1(sí): incidencia Resuelta → sin alerta")
    void cb08() {
        String codigo = registrarCritica().codigo();
        cambiarEstadoIncidencia(codigo, "RESUELTA");

        assertThat(monitorear.evaluar(cicloActivo(codigo), lima(lunes(9, 36)))).isFalse();
        assertThat(eventosHistorial(codigo)).doesNotContain("ALERTA_80");
    }

    @Test
    @DisplayName("CB09 Monitorear M2(< umbral): consumo 79,2 % → sin alerta")
    void cb09() {
        String codigo = registrarCritica().codigo();

        assertThat(monitorear.evaluar(cicloActivo(codigo), lima(lunes(9, 35)))).isFalse();
    }

    @Test
    @DisplayName("CB10 Monitorear M2(≥ 100 %): consumo 100 % → sin alerta (prevalece CU10)")
    void cb10() {
        String codigo = registrarCritica().codigo();

        assertThat(monitorear.evaluar(cicloActivo(codigo), lima(lunes(10, 0)))).isFalse();
    }

    @Test
    @DisplayName("CB11 Monitorear M3(sí): alerta ya emitida → no se duplica")
    void cb11() {
        String codigo = registrarCritica().codigo();
        Long ciclo = cicloActivo(codigo);
        monitorear.evaluar(ciclo, lima(lunes(9, 36)));

        assertThat(monitorear.evaluar(ciclo, lima(lunes(9, 45)))).isFalse();
        assertThat(eventosHistorial(codigo)).containsExactly("CREACION", "ALERTA_80");
    }

    @Test
    @DisplayName("CB12 Monitorear M3(no): consumo 80 % → alerta; avisos a bandeja y Supervisor")
    void cb12() {
        String codigo = registrarCritica().codigo();

        assertThat(monitorear.evaluar(cicloActivo(codigo), lima(lunes(9, 36)))).isTrue();
        assertThat(eventosHistorial(codigo)).containsExactly("CREACION", "ALERTA_80");
        assertThat(destinatariosAvisos(codigo, "ALERTA_80")).containsExactly("N1-INFRAESTRUCTURA", "SUPERVISOR_OTI");
    }

    @Test
    @DisplayName("CB19 Monitorear M1 (ciclo inactivo): ciclo ya vencido → sin alerta")
    void cb19() {
        String codigo = registrarCritica().codigo();
        Long cicloN1 = cicloActivo(codigo);
        escalar.evaluar(cicloN1, lima(lunes(10, 0)));

        assertThat(monitorear.evaluar(cicloN1, lima(lunes(10, 0)))).isFalse();
        assertThat(eventosHistorial(codigo)).doesNotContain("ALERTA_80");
    }

    @Test
    @DisplayName("CB20 Monitorear (umbral de la política): política con 70 % → sin alerta a 69,2 % (83 min); alerta a 70 % (84 min)")
    void cb20() {
        jdbc.update("UPDATE politica_sla SET porcentaje_alerta = 70 WHERE prioridad = 'CRITICA'");
        String codigo = registrarCritica().codigo();
        Long ciclo = cicloActivo(codigo);

        assertThat(monitorear.evaluar(ciclo, lima(lunes(9, 23)))).isFalse();
        assertThat(monitorear.evaluar(ciclo, lima(lunes(9, 24)))).isTrue();
    }
}
