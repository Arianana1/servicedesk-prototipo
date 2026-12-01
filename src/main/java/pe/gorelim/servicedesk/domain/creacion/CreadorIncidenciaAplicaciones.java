package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.excepciones.ValidacionException;
import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.IncidenciaAplicaciones;

/** Creador concreto: exige sistemaAfectado (si falta, ValidacionException) y fija la bandeja inicial N1-APLICACIONES. */
public class CreadorIncidenciaAplicaciones extends CreadorIncidencia {

    @Override
    protected Incidencia crearProducto(DatosRegistro datos) {
        if (vacio(datos.sistemaAfectado())) {
            throw ValidacionException.deCampo("sistemaAfectado", "Ingrese el sistema afectado.");
        }
        return new IncidenciaAplicaciones(datos.sistemaAfectado().strip());
    }

    @Override
    protected String bandejaInicial() {
        return "N1-APLICACIONES";
    }

    @Override
    public Categoria categoria() {
        return Categoria.APLICACIONES;
    }
}
