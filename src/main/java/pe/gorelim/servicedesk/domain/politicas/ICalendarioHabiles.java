package pe.gorelim.servicedesk.domain.politicas;

import java.time.Instant;

/** Cómputo de tiempo hábil: lunes a viernes [08:00, 18:00) de Lima, sin feriados, granularidad de 1 minuto. */
public interface ICalendarioHabiles {

    /** El mismo instante si es hábil; si no, el siguiente instante hábil. */
    Instant siguienteInstanteHabil(Instant instante);

    /** Suma minutos hábiles a partir del siguiente instante hábil de {@code inicio}. */
    Instant sumarMinutosHabiles(Instant inicio, long minutos);

    /** Minutos hábiles transcurridos entre dos instantes (0 si {@code hasta} no es posterior). */
    long minutosHabilesEntre(Instant desde, Instant hasta);
}
