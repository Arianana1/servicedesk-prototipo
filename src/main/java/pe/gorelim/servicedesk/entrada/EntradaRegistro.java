package pe.gorelim.servicedesk.entrada;

import org.springframework.web.multipart.MultipartFile;
import pe.gorelim.servicedesk.application.ArchivoAdjunto;
import pe.gorelim.servicedesk.application.ComandoRegistro;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Conversión común de la entrada HTTP (portal y API) al comando de CU01, para que el portal
 * y la API no dependan entre sí (defecto D06). No valida: solo traduce.
 */
public final class EntradaRegistro {

    private EntradaRegistro() {
    }

    public static ComandoRegistro comando(String tipoId, String areaId, String urgencia, String descripcion,
                                          String codigoEquipo, String sistemaAfectado, MultipartFile adjunto,
                                          String solicitante) {
        return new ComandoRegistro(tipoId, areaId, urgencia, descripcion, codigoEquipo, sistemaAfectado,
                adjunto(adjunto), solicitante);
    }

    /** Convierte el archivo recibido; un campo de archivo sin selección (sin nombre ni bytes) equivale a no adjuntar. */
    public static ArchivoAdjunto adjunto(MultipartFile archivo) {
        if (archivo == null) {
            return null;
        }
        String nombre = archivo.getOriginalFilename();
        if (archivo.isEmpty() && (nombre == null || nombre.isBlank())) {
            return null;
        }
        try {
            return new ArchivoAdjunto(nombre, archivo.getBytes());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo adjunto", e);
        }
    }
}
