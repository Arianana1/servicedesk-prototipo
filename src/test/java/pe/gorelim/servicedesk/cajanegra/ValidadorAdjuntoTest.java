package pe.gorelim.servicedesk.cajanegra;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.gorelim.servicedesk.domain.politicas.ValidadorAdjunto;
import pe.gorelim.servicedesk.soporte.Archivos;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** Tamaño (valores límite) y contenido real (particiones) del adjunto: CN19–CN25. */
class ValidadorAdjuntoTest {

    private final ValidadorAdjunto validador = new ValidadorAdjunto();

    @Test
    @DisplayName("CN19 PDF de 10 485 759 bytes → válido")
    void cn19() {
        assertThat(validador.validar(Archivos.pdfDeTamanio(10_485_759))).isEmpty();
    }

    @Test
    @DisplayName("CN20 PDF de 10 485 760 bytes (máximo) → válido")
    void cn20() {
        assertThat(validador.validar(Archivos.pdfDeTamanio(10_485_760))).isEmpty();
    }

    @Test
    @DisplayName("CN21 PDF de 10 485 761 bytes → rechazado")
    void cn21() {
        assertThat(validador.validar(Archivos.pdfDeTamanio(10_485_761))).isPresent();
    }

    @Test
    @DisplayName("CN22 Contenido JPG real → image/jpeg")
    void cn22() {
        byte[] jpg = Archivos.jpgReal();
        assertThat(validador.validar(jpg)).isEmpty();
        assertThat(validador.detectarTipo(jpg)).contains("image/jpeg");
    }

    @Test
    @DisplayName("CN23 Contenido PNG real → image/png")
    void cn23() {
        byte[] png = Archivos.pngReal();
        assertThat(validador.validar(png)).isEmpty();
        assertThat(validador.detectarTipo(png)).contains("image/png");
    }

    @Test
    @DisplayName("CN24 Texto con extensión .pdf → rechazado")
    void cn24() {
        byte[] texto = "Este archivo se llama informe.pdf pero es texto".getBytes(StandardCharsets.UTF_8);
        assertThat(validador.validar(texto)).isPresent();
    }

    @Test
    @DisplayName("CN25 Archivo vacío → rechazado")
    void cn25() {
        assertThat(validador.validar(new byte[0])).isPresent();
    }
}
