package pe.gorelim.servicedesk.entrada;

import org.springframework.web.multipart.MultipartFile;
import pe.gorelim.servicedesk.application.ArchivoAdjunto;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Conversión común de la entrada HTTP (portal y API) para que ninguno dependa del otro (defecto D06).
 * No valida: solo traduce el archivo recibido.
 */
public final class EntradaRegistro {

    private EntradaRegistro() {
    }

    /** Convierte el archivo; un campo de archivo sin selección (sin nombre ni bytes) equivale a no adjuntar. */
    public static ArchivoAdjunto archivo(MultipartFile f) {
        if (f == null) {
            return null;
        }
        String nombre = f.getOriginalFilename();
        if (f.isEmpty() && (nombre == null || nombre.isBlank())) {
            return null;
        }
        try {
            return new ArchivoAdjunto(nombre, f.getBytes());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo adjunto", e);
        }
    }
}
