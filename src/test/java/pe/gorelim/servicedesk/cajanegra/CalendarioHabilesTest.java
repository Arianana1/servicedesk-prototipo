package pe.gorelim.servicedesk.cajanegra;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.domain.politicas.CalendarioHabiles;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Valores límite y particiones del calendario hábil (sección 3.1): CN10–CN18. */
class CalendarioHabilesTest {

    /** Selección referencial de feriados 2026 (Anexo C). */
    private static final List<LocalDate> FERIADOS_2026 = List.of(
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 2), LocalDate.of(2026, 4, 3),
            LocalDate.of(2026, 5, 1), LocalDate.of(2026, 6, 29), LocalDate.of(2026, 7, 28),
            LocalDate.of(2026, 7, 29), LocalDate.of(2026, 8, 30), LocalDate.of(2026, 10, 8),
            LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 25));

    private final ICalendarioHabiles calendario = new CalendarioHabiles(FormatoFecha.ZONA_LIMA, FERIADOS_2026);

    private static Instant lima(int anio, int mes, int dia, int hora, int minuto) {
        return LocalDateTime.of(anio, mes, dia, hora, minuto).atZone(FormatoFecha.ZONA_LIMA).toInstant();
    }

    @Test
    @DisplayName("CN10 Registro lunes 07:59 → inicio 08:00")
    void cn10() {
        assertThat(calendario.siguienteInstanteHabil(lima(2026, 11, 23, 7, 59))).isEqualTo(lima(2026, 11, 23, 8, 0));
    }

    @Test
    @DisplayName("CN11 Registro lunes 08:00 → inicio 08:00")
    void cn11() {
        assertThat(calendario.siguienteInstanteHabil(lima(2026, 11, 23, 8, 0))).isEqualTo(lima(2026, 11, 23, 8, 0));
    }

    @Test
    @DisplayName("CN12 Registro lunes 17:59 → inicio 17:59")
    void cn12() {
        assertThat(calendario.siguienteInstanteHabil(lima(2026, 11, 23, 17, 59))).isEqualTo(lima(2026, 11, 23, 17, 59));
    }

    @Test
    @DisplayName("CN13 Registro lunes 18:00 → inicio martes 08:00")
    void cn13() {
        assertThat(calendario.siguienteInstanteHabil(lima(2026, 11, 23, 18, 0))).isEqualTo(lima(2026, 11, 24, 8, 0));
    }

    @Test
    @DisplayName("CN14 Registro sábado 10:00 → inicio lunes 08:00")
    void cn14() {
        assertThat(calendario.siguienteInstanteHabil(lima(2026, 11, 21, 10, 0))).isEqualTo(lima(2026, 11, 23, 8, 0));
    }

    @Test
    @DisplayName("CN15 Registro en feriado (vie 25/12) → inicio lun 28/12 08:00")
    void cn15() {
        assertThat(calendario.siguienteInstanteHabil(lima(2026, 12, 25, 10, 0))).isEqualTo(lima(2026, 12, 28, 8, 0));
    }

    @Test
    @DisplayName("CN16 Alta (240 min) desde viernes 17:00 → vence lunes 11:00")
    void cn16() {
        assertThat(calendario.sumarMinutosHabiles(lima(2026, 11, 20, 17, 0), 240)).isEqualTo(lima(2026, 11, 23, 11, 0));
    }

    @Test
    @DisplayName("CN17 Baja (1440 min) desde lunes 08:00 → vence miércoles 12:00")
    void cn17() {
        assertThat(calendario.sumarMinutosHabiles(lima(2026, 11, 23, 8, 0), 1440)).isEqualTo(lima(2026, 11, 25, 12, 0));
    }

    @Test
    @DisplayName("CN18 Minutos hábiles entre vie 17:00 y lun 09:00 → 120")
    void cn18() {
        assertThat(calendario.minutosHabilesEntre(lima(2026, 11, 20, 17, 0), lima(2026, 11, 23, 9, 0))).isEqualTo(120);
    }
}
