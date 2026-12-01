package pe.gorelim.servicedesk.domain.modelo;

import java.util.Arrays;
import java.util.Optional;

/** Urgencia declarada por el usuario al registrar la incidencia. */
public enum Urgencia {
    ALTA,
    MEDIA,
    BAJA;

    /** Convierte el texto recibido sin lanzar excepción; vacío si no corresponde a ninguna urgencia. */
    public static Optional<Urgencia> desde(String texto) {
        if (texto == null) {
            return Optional.empty();
        }
        String valor = texto.strip();
        return Arrays.stream(values()).filter(u -> u.name().equalsIgnoreCase(valor)).findFirst();
    }
}
