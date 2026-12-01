package pe.gorelim.servicedesk.cajablanca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import pe.gorelim.servicedesk.application.EscalarSlaUC;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.RegistroResultado;
import pe.gorelim.servicedesk.application.ResultadoEscalamiento;
import pe.gorelim.servicedesk.soporte.PruebaIntegracion;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Caminos independientes de EscalarSlaUC.evaluar (V(G) = 6, Figura 29): CB01–CB06, más CB07
 * (incidencia Reabierta escala). Ticket Crítico registrado el lunes 08:00: el ciclo N1 vence a las 10:00.
 */
class EscalarSlaUCTest extends PruebaIntegracion {

    @Autowired
    private EscalarSlaUC escalar;

    private static Instant lima(LocalDateTime hora) {
        return hora.atZone(FormatoFecha.ZONA_LIMA).toInstant();
    }

    @Test
    @DisplayName("CB01 Camino 1-D1(no)-2: ciclo ya cerrado → SIN_CAMBIO; sin historial")
    void cb01() {
        String codigo = registrarCritica().codigo();
        Long cicloN1 = cicloActivo(codigo);
        escalar.evaluar(cicloN1, lima(lunes(10, 0)));
        int eventos = contar("registro_historial");

        assertThat(escalar.evaluar(cicloN1, lima(lunes(10, 5)))).isEqualTo(ResultadoEscalamiento.SIN_CAMBIO);
        assertThat(contar("registro_historial")).isEqualTo(eventos);
    }

    @Test
    @DisplayName("CB02 Camino 1-D1-D2(sí)-3: incidencia Resuelta → CICLO_CERRADO; ciclo CERRADO")
    void cb02() {
        String codigo = registrarCritica().codigo();
        Long ciclo = cicloActivo(codigo);
        cambiarEstadoIncidencia(codigo, "RESUELTA");

        assertThat(escalar.evaluar(ciclo, lima(lunes(10, 0)))).isEqualTo(ResultadoEscalamiento.CICLO_CERRADO);
        assertThat(estadoCiclo(ciclo)).isEqualTo("CERRADO");
    }

    @Test
    @DisplayName("CB03 Camino 1-D1-D2-D3(sí)-4: consumo 99,2 % → SIN_CAMBIO")
    void cb03() {
        String codigo = registrarCritica().codigo();
        Long ciclo = cicloActivo(codigo);

        assertThat(escalar.evaluar(ciclo, lima(lunes(9, 59)))).isEqualTo(ResultadoEscalamiento.SIN_CAMBIO);
        assertThat(estadoCiclo(ciclo)).isEqualTo("ACTIVO");
    }

    @Test
    @DisplayName("CB04 Camino 1-D1-D2-D3-D4(sí)-5: escalamiento ya registrado → SIN_CAMBIO (idempotencia)")
    void cb04() {
        String codigo = registrarCritica().codigo();
        Long ciclo = cicloActivo(codigo);
        jdbc.update("INSERT INTO registro_historial (incidencia_id, ciclo_id, tipo_evento, estado_nuevo, nivel_destino, "
                + "actor, instante, detalle) VALUES (?, ?, 'ESCALAMIENTO', 'ESCALADA', 'N2', 'PlanificadorSla', ?, "
                + "'registrado previamente')",
                idIncidencia(codigo), ciclo, java.sql.Timestamp.from(lima(lunes(10, 0))));

        assertThat(escalar.evaluar(ciclo, lima(lunes(10, 0)))).isEqualTo(ResultadoEscalamiento.SIN_CAMBIO);
        assertThat(contarCiclos(codigo)).isEqualTo(1);
        assertThat(incidencia(codigo)).containsEntry("NIVEL_ACTUAL", "N1");
    }

    @Test
    @DisplayName("CB05 Camino …-D5(sí)-7: vence el ciclo del Supervisor OTI → VENCIMIENTO_FINAL; sin nuevo ciclo; aviso al Supervisor")
    void cb05() {
        String codigo = registrarCritica().codigo();
        escalar.evaluar(cicloActivo(codigo), lima(lunes(10, 0)));
        escalar.evaluar(cicloActivo(codigo), lima(lunes(12, 0)));
        Long cicloSupervisor = cicloActivo(codigo);

        assertThat(escalar.evaluar(cicloSupervisor, lima(lunes(14, 0))))
                .isEqualTo(ResultadoEscalamiento.VENCIMIENTO_FINAL);
        assertThat(estadoCiclo(cicloSupervisor)).isEqualTo("VENCIDO_FINAL");
        assertThat(contarCiclos(codigo)).isEqualTo(3);
        assertThat(incidencia(codigo)).containsEntry("NIVEL_ACTUAL", "SUPERVISOR_OTI").containsEntry("ESTADO", "ESCALADA");
        assertThat(destinatariosAvisos(codigo, "VENCIMIENTO_FINAL")).containsExactly("SUPERVISOR_OTI");
    }

    @Test
    @DisplayName("CB06 Camino …-D5(no)-8: ciclo N1 vencido → ESCALADO a N2; nuevo ciclo vence 12:00; 4 avisos")
    void cb06() {
        RegistroResultado registro = registrarCritica();
        String codigo = registro.codigo();
        Long cicloN1 = cicloActivo(codigo);

        assertThat(escalar.evaluar(cicloN1, lima(lunes(10, 0)))).isEqualTo(ResultadoEscalamiento.ESCALADO);

        assertThat(estadoCiclo(cicloN1)).isEqualTo("VENCIDO");
        Long cicloN2 = cicloActivo(codigo);
        assertThat(jdbc.queryForObject("SELECT nivel FROM ciclo_sla WHERE id = ?", String.class, cicloN2)).isEqualTo("N2");
        assertThat(jdbc.queryForObject("SELECT vencimiento FROM ciclo_sla WHERE id = ?", java.sql.Timestamp.class, cicloN2)
                .toInstant()).isEqualTo(lima(lunes(12, 0)));
        assertThat(incidencia(codigo)).containsEntry("ESTADO", "ESCALADA").containsEntry("BANDEJA", "N2");
        assertThat(destinatariosAvisos(codigo, "ESCALAMIENTO"))
                .containsExactly("N2", "N1-INFRAESTRUCTURA", "SUPERVISOR_OTI", "ufinal");
    }

    @Test
    @DisplayName("CB07 Camino …-D5(no)-8: incidencia Reabierta con ciclo vencido → ESCALADO")
    void cb07() {
        String codigo = registrarCritica().codigo();
        cambiarEstadoIncidencia(codigo, "REABIERTA");

        assertThat(escalar.evaluar(cicloActivo(codigo), lima(lunes(10, 0)))).isEqualTo(ResultadoEscalamiento.ESCALADO);
        assertThat(incidencia(codigo)).containsEntry("ESTADO", "ESCALADA").containsEntry("NIVEL_ACTUAL", "N2");
    }
}
