package pe.gorelim.servicedesk.soporte;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Contenidos reales de archivo para las pruebas de adjuntos. */
public final class Archivos {

    private Archivos() {
    }

    public static byte[] jpgReal() {
        return imagen("jpg");
    }

    public static byte[] pngReal() {
        return imagen("png");
    }

    /** PDF mínimo válido. */
    public static byte[] pdfReal() {
        String pdf = """
                %PDF-1.4
                1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj
                2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj
                3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 200 200] >> endobj
                trailer << /Root 1 0 R >>
                %%EOF
                """;
        return pdf.getBytes(StandardCharsets.US_ASCII);
    }

    /** PDF del tamaño exacto indicado (cabecera real y relleno). */
    public static byte[] pdfDeTamanio(int bytes) {
        byte[] contenido = new byte[bytes];
        Arrays.fill(contenido, (byte) ' ');
        byte[] cabecera = pdfReal();
        System.arraycopy(cabecera, 0, contenido, 0, Math.min(cabecera.length, bytes));
        return contenido;
    }

    /** Imagen GIF real: su firma no está permitida. */
    public static byte[] gif() {
        return imagen("gif");
    }

    private static byte[] imagen(String formato) {
        BufferedImage imagen = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        imagen.setRGB(1, 1, 0x8B1D2C);
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            if (!ImageIO.write(imagen, formato, salida)) {
                throw new IllegalStateException("Formato no soportado: " + formato);
            }
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
