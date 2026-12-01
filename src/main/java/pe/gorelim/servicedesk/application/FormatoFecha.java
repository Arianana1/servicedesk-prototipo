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

    /** Fecha y hora de Lima sin sufijo, para la interfaz (dd/MM/yyyy HH:mm). */
    public static String limaCorto(Instant instante) {
        return instante == null ? "" : FORMATO.format(instante);
    }

    public static String lima(Instant instante) {
        return instante == null ? "" : FORMATO.format(instante) + " (hora de Lima)";
    }
}
