package pe.gorelim.servicedesk.cajablanca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import pe.gorelim.servicedesk.application.puertos.IRegistroHistorialRepositorio;
import pe.gorelim.servicedesk.domain.modelo.RegistroHistorial;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;
import pe.gorelim.servicedesk.soporte.PruebaIntegracion;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Restricción única (ciclo, tipo de evento) del historial (ADR-04): CB21. */
class RestriccionUnicaHistorialTest extends PruebaIntegracion {

    @Autowired
    private IRegistroHistorialRepositorio historial;

    @Test
    @DisplayName("CB21 Restricción única (ADR-04): segundo evento ALERTA_80 del mismo ciclo → DataIntegrityViolationException")
    void cb21() {
        Instant instante = Instant.parse("2026-11-23T14:36:00Z");
        historial.save(new RegistroHistorial(10L, 77L, TipoEvento.ALERTA_80, instante, "Primera alerta"));

        assertThatThrownBy(() ->
                historial.save(new RegistroHistorial(10L, 77L, TipoEvento.ALERTA_80, instante, "Alerta repetida")))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(contar("registro_historial")).isEqualTo(1);
    }
}
