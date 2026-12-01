package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.modelo.Urgencia;

/**
 * Datos del registro que recibe el creador. El dato propio de cada categoría (codigoEquipo o
 * sistemaAfectado) lo valida el creador concreto al instanciar el producto (Figura 18).
 */
public record DatosRegistro(
        Urgencia urgencia,
        String descripcion,
        String codigoEquipo,
        String sistemaAfectado,
        String registradoPor) {
}
