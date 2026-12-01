package pe.gorelim.servicedesk.application;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Presentación de instantes en hora de Lima (los instantes se almacenan en UTC). */
public final class FormatoFecha {

    public static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZONA_LIMA);

    private FormatoFecha() {
    }

    /** dd/MM/yyyy HH:mm en hora de Lima. */
    public static String lima(Instant t) {
        return t == null ? "" : FORMATO.format(t);
    }
}
