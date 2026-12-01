package pe.gorelim.servicedesk.application;

/** Archivo recibido en la entrada HTTP, independiente de la API de Servlet. */
public record ArchivoAdjunto(String nombre, byte[] contenido) {

    public ArchivoAdjunto {
        nombre = (nombre == null || nombre.isBlank()) ? "adjunto" : nombre;
        contenido = contenido == null ? new byte[0] : contenido;
    }

    public long tamanio() {
        return contenido.length;
    }
}
