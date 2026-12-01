package pe.gorelim.servicedesk.cajanegra;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.gorelim.servicedesk.soporte.PruebaIntegracion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API interna IJobsSLA (CU10 y regla CU09): CN39, CN51 y el recorrido continuo CN40–CN46. */
class JobsSlaApiTest extends PruebaIntegracion {

    @Test
    @DisplayName("CN39 Job sin token interno → 401")
    void cn39() throws Exception {
        mvc.perform(post("/internal/jobs/evaluar-sla")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CN51 Job con token incorrecto → 401")
    void cn51() throws Exception {
        mvc.perform(post("/internal/jobs/evaluar-sla").header("X-Internal-Token", "token-equivocado"))
                .andExpect(status().isUnauthorized());
    }

    /** Los casos CN40 a CN46 se verifican en un único recorrido continuo del mismo ticket (nota de la Tabla 16). */
    @Test
    @DisplayName("CN40–CN46 Recorrido continuo de un ticket Crítico: alerta 80 %, escalamientos y vencimiento final")
    void cn40aCn46() throws Exception {
        reloj.fijarLima(lunes(8, 0));
        enviarComoUsuarioFinal(ticketCaidaDeRed())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.prioridad").value("CRITICA"))
                .andExpect(jsonPath("$.venceEn").value("2026-11-23T15:00:00Z"));
        String codigo = "INC-202611-0001";

        // CN40 — Ciclo crítico al 79,2 % (95 min): sin alerta ni escalamiento.
        reloj.fijarLima(lunes(9, 35));
        ejecutarJob().andExpect(status().isOk())
                .andExpect(jsonPath("$.evaluados").value(1))
                .andExpect(jsonPath("$.alertas").value(0))
                .andExpect(jsonPath("$.escalados").value(0));

        // CN41 — Ciclo crítico al 80 % (96 min): una alerta.
        reloj.fijarLima(lunes(9, 36));
        ejecutarJob().andExpect(status().isOk())
                .andExpect(jsonPath("$.alertas").value(1))
                .andExpect(jsonPath("$.escalados").value(0));

        // CN42 — Ciclo crítico al 99,2 % (119 min): sin alerta repetida ni escalamiento.
        reloj.fijarLima(lunes(9, 59));
        ejecutarJob().andExpect(status().isOk())
                .andExpect(jsonPath("$.alertas").value(0))
                .andExpect(jsonPath("$.escalados").value(0));

        // CN43 — Ciclo crítico al 100 % (120 min): escala a N2; estado Escalada.
        reloj.fijarLima(lunes(10, 0));
        ejecutarJob().andExpect(status().isOk())
                .andExpect(jsonPath("$.escalados").value(1));
        assertThat(incidencia(codigo)).containsEntry("NIVEL", "N2").containsEntry("ESTADO", "ESCALADA")
                .containsEntry("BANDEJA", "N2-INFRAESTRUCTURA");

        // CN44 — Repetir la evaluación en el mismo instante: sin doble escalamiento.
        ejecutarJob().andExpect(status().isOk())
                .andExpect(jsonPath("$.escalados").value(0))
                .andExpect(jsonPath("$.errores").value(0));
        assertThat(contarCiclos(codigo)).isEqualTo(2);

        // CN45 — Vence el ciclo N2 (12:00): escala a Supervisor OTI.
        reloj.fijarLima(lunes(12, 0));
        ejecutarJob().andExpect(status().isOk())
                .andExpect(jsonPath("$.escalados").value(1));
        assertThat(incidencia(codigo)).containsEntry("NIVEL", "SUPERVISOR_OTI")
                .containsEntry("BANDEJA", "SUPERVISOR-OTI");

        // CN46 — Vence el ciclo del Supervisor (14:00): incumplimiento final; 3 ciclos; historial completo.
        reloj.fijarLima(lunes(14, 0));
        ejecutarJob().andExpect(status().isOk())
                .andExpect(jsonPath("$.vencimientosFinales").value(1))
                .andExpect(jsonPath("$.escalados").value(0));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ciclo_sla WHERE estado = 'ACTIVO'", Integer.class)).isZero();
        assertThat(contarCiclos(codigo)).isEqualTo(3);
        assertThat(eventosHistorial(codigo))
                .containsExactly("CREACION", "ALERTA_80", "ESCALAMIENTO", "ESCALAMIENTO", "VENCIMIENTO_FINAL");

        ejecutarJob().andExpect(jsonPath("$.evaluados").value(0));
    }
}
