package pe.gorelim.servicedesk.application;

/**
 * Entrada de CU01 tal como llega del portal o de la API. La urgencia se recibe como texto para que
 * {@link ValidadorRegistroIncidencia} la valide junto con los demás campos (FE1, defecto D03).
 */
public record ComandoRegistro(
        Long tipoId,
        Long areaId,
        String urgencia,
        String descripcion,
        String codigoEquipo,
        String sistemaAfectado,
        ArchivoAdjunto adjunto,
        String usuario) {
}
