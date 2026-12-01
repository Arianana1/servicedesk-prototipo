package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.modelo.AreaInstitucional;
import pe.gorelim.servicedesk.domain.modelo.TipoIncidencia;
import pe.gorelim.servicedesk.domain.modelo.Urgencia;

/**
 * Datos generales ya validados que recibe el creador. El dato propio de cada categoría
 * (codigoEquipo o sistemaAfectado) lo valida el creador concreto al instanciar el producto.
 */
public record DatosRegistro(
        TipoIncidencia tipo,
        AreaInstitucional area,
        Urgencia urgencia,
        String descripcion,
        String codigoEquipo,
        String sistemaAfectado,
        String solicitante) {
}
