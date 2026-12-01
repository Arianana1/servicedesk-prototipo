package pe.gorelim.servicedesk.domain.politicas;

import pe.gorelim.servicedesk.domain.excepciones.ErrorCampo;

import java.util.List;
import java.util.Optional;

/**
 * Valida el adjunto por su tamaño y por su contenido real (firmas o «magic bytes»),
 * sin usar el nombre ni la extensión del archivo (FE2).
 */
public final class ValidadorAdjunto {

    public static final long TAMANO_MAXIMO = 10_485_760L;
    private static final String CAMPO = "adjunto";

    private record Firma(String tipoContenido, byte[] bytes) {
    }

    private static final List<Firma> FIRMAS = List.of(
            new Firma("image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
            new Firma("image/png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}),
            new Firma("application/pdf", new byte[]{0x25, 0x50, 0x44, 0x46, 0x2D}));

    private ValidadorAdjunto() {
    }

    /** Error del campo «adjunto» si el contenido no es válido; vacío si es válido. */
    public static Optional<ErrorCampo> validar(byte[] contenido) {
        if (contenido == null || contenido.length == 0) {
            return error("El archivo adjunto está vacío.");
        }
        if (contenido.length > TAMANO_MAXIMO) {
            return error("El archivo adjunto supera el máximo de 10 MB (10 485 760 bytes).");
        }
        if (tipoReal(contenido).isEmpty()) {
            return error("El contenido del archivo no corresponde a una imagen JPG o PNG ni a un PDF.");
        }
        return Optional.empty();
    }

    /** Tipo de contenido según la firma real; vacío si no es JPG, PNG ni PDF. */
    public static Optional<String> tipoReal(byte[] contenido) {
        if (contenido == null) {
            return Optional.empty();
        }
        return FIRMAS.stream()
                .filter(firma -> empiezaCon(contenido, firma.bytes()))
                .map(Firma::tipoContenido)
                .findFirst();
    }

    private static Optional<ErrorCampo> error(String mensaje) {
        return Optional.of(new ErrorCampo(CAMPO, mensaje));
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
