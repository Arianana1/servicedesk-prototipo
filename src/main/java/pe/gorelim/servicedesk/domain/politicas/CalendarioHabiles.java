package pe.gorelim.servicedesk.domain.politicas;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

/** Implementación de la regla de calendario de la sección 3.1 con una zona y un conjunto de feriados. */
public final class CalendarioHabiles implements ICalendarioHabiles {

    public static final LocalTime APERTURA = LocalTime.of(8, 0);
    public static final LocalTime CIERRE = LocalTime.of(18, 0);
    private static final Set<DayOfWeek> FIN_DE_SEMANA = EnumSet.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);

    private final ZoneId zona;
    private final Set<LocalDate> feriados;

    public CalendarioHabiles(ZoneId zona, Collection<LocalDate> feriados) {
        this.zona = zona;
        this.feriados = Set.copyOf(feriados);
    }

    public boolean esDiaHabil(LocalDate fecha) {
        return !FIN_DE_SEMANA.contains(fecha.getDayOfWeek()) && !feriados.contains(fecha);
    }

    @Override
    public Instant siguienteInstanteHabil(Instant instante) {
        return aInstante(siguienteHabil(aLocal(instante)));
    }

    @Override
    public Instant sumarMinutosHabiles(Instant inicio, long minutos) {
        if (minutos < 0) {
            throw new IllegalArgumentException("Los minutos a sumar no pueden ser negativos");
        }
        LocalDateTime cursor = siguienteHabil(aLocal(inicio));
        long restantes = minutos;
        while (true) {
            long disponibles = Duration.between(cursor, cursor.toLocalDate().atTime(CIERRE)).toMinutes();
            if (restantes <= disponibles) {
                return aInstante(cursor.plusMinutes(restantes));
            }
            restantes -= disponibles;
            cursor = siguienteHabil(cursor.toLocalDate().atTime(CIERRE));
        }
    }

    @Override
    public long minutosHabilesEntre(Instant desde, Instant hasta) {
        LocalDateTime inicio = aLocal(desde);
        LocalDateTime fin = aLocal(hasta);
        if (!fin.isAfter(inicio)) {
            return 0;
        }
        long total = 0;
        for (LocalDate dia = inicio.toLocalDate(); !dia.isAfter(fin.toLocalDate()); dia = dia.plusDays(1)) {
            if (esDiaHabil(dia)) {
                LocalDateTime desdeDia = mayor(inicio, dia.atTime(APERTURA));
                LocalDateTime hastaDia = menor(fin, dia.atTime(CIERRE));
                if (hastaDia.isAfter(desdeDia)) {
                    total += Duration.between(desdeDia, hastaDia).toMinutes();
                }
            }
        }
        return total;
    }

    private LocalDateTime siguienteHabil(LocalDateTime momento) {
        LocalDateTime cursor = momento;
        while (!esDiaHabil(cursor.toLocalDate()) || !cursor.toLocalTime().isBefore(CIERRE)) {
            cursor = cursor.toLocalDate().plusDays(1).atTime(APERTURA);
        }
        return cursor.toLocalTime().isBefore(APERTURA) ? cursor.toLocalDate().atTime(APERTURA) : cursor;
    }

    private LocalDateTime aLocal(Instant instante) {
        return LocalDateTime.ofInstant(instante, zona).truncatedTo(ChronoUnit.MINUTES);
    }

    private Instant aInstante(LocalDateTime local) {
        return local.atZone(zona).toInstant();
    }

    private static LocalDateTime mayor(LocalDateTime a, LocalDateTime b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDateTime menor(LocalDateTime a, LocalDateTime b) {
        return a.isBefore(b) ? a : b;
    }
}
