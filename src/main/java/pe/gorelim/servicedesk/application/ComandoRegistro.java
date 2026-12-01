package pe.gorelim.servicedesk.application;

/**
 * Entrada de CU01 tal como llega del portal o de la API. Los campos se reciben como texto para que
 * {@link ValidadorRegistroIncidencia} informe todos los errores a la vez (FE1, defecto D03).
 */
public record ComandoRegistro(
        String tipoId,
        String areaId,
        String urgencia,
        String descripcion,
        String codigoEquipo,
        String sistemaAfectado,
        ArchivoAdjunto adjunto,
        String solicitante) {
}
