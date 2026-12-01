package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.excepciones.ValidacionException;
import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.IncidenciaInfraestructura;

/** Creador concreto: exige codigoEquipo (si falta, ValidacionException) y fija la bandeja inicial N1-INFRAESTRUCTURA. */
public class CreadorIncidenciaInfraestructura extends CreadorIncidencia {

    @Override
    protected Incidencia crearProducto(DatosRegistro datos) {
        if (vacio(datos.codigoEquipo())) {
            throw ValidacionException.deCampo("codigoEquipo", "Ingrese el código patrimonial o la ubicación del equipo.");
        }
        return new IncidenciaInfraestructura(datos.codigoEquipo().strip());
    }

    @Override
    protected String bandejaInicial() {
        return "N1-INFRAESTRUCTURA";
    }

    @Override
    public Categoria categoria() {
        return Categoria.INFRAESTRUCTURA;
    }
}
