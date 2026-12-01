package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.IncidenciaInfraestructura;

/** Creador concreto de incidencias de Infraestructura (bandeja N1-INFRAESTRUCTURA). */
public class CreadorIncidenciaInfraestructura extends CreadorIncidencia {

    @Override
    public Categoria categoria() {
        return Categoria.INFRAESTRUCTURA;
    }

    @Override
    protected Incidencia crearProducto(DatosRegistro datos) {
        String codigoEquipo = exigirDatoPropio(datos.codigoEquipo(), "codigoEquipo",
                "el código patrimonial o la ubicación del equipo");
        return new IncidenciaInfraestructura(datos, codigoEquipo);
    }

    @Override
    protected String bandejaInicial() {
        return "N1-INFRAESTRUCTURA";
    }
}
