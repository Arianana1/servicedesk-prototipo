package pe.gorelim.servicedesk.domain.politicas;

import java.util.List;
import java.util.Optional;

/**
 * Valida el adjunto por su tamaño y por su contenido real (firmas o «magic bytes»),
 * sin usar el nombre ni la extensión del archivo (FE2).
 */
public class ValidadorAdjunto {

    public static final long TAMANIO_MAXIMO = 10_485_760L;

    private record Firma(String tipoMime, byte[] bytes) {
    }

    private static final List<Firma> FIRMAS = List.of(
            new Firma("image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
            new Firma("image/png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}),
            new Firma("application/pdf", new byte[]{0x25, 0x50, 0x44, 0x46, 0x2D}));

    /** Devuelve el mensaje de error si el adjunto no es válido; vacío si es válido. */
    public Optional<String> validar(byte[] contenido) {
        if (contenido == null || contenido.length == 0) {
            return Optional.of("El archivo adjunto está vacío.");
        }
        if (contenido.length > TAMANIO_MAXIMO) {
            return Optional.of("El archivo adjunto supera el máximo de 10 MB (10 485 760 bytes).");
        }
        if (detectarTipo(contenido).isEmpty()) {
            return Optional.of("El contenido del archivo no corresponde a una imagen JPG o PNG ni a un PDF.");
        }
        return Optional.empty();
    }

    /** Tipo MIME según la firma real del contenido; vacío si no es JPG, PNG ni PDF. */
    public Optional<String> detectarTipo(byte[] contenido) {
        if (contenido == null) {
            return Optional.empty();
        }
        return FIRMAS.stream()
                .filter(firma -> empiezaCon(contenido, firma.bytes()))
                .map(Firma::tipoMime)
                .findFirst();
    }

    /** Tipo MIME de un contenido ya validado. */
    public String tipoMime(byte[] contenido) {
        return detectarTipo(contenido)
                .orElseThrow(() -> new IllegalArgumentException("Contenido de adjunto no permitido"));
    }

    private static boolean empiezaCon(byte[] contenido, byte[] firma) {
        if (contenido.length < firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if (contenido[i] != firma[i]) {
                return false;
            }
        }
        return true;
    }
}
