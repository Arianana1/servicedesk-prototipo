package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.IncidenciaAplicaciones;

/** Creador concreto de incidencias de Aplicaciones (bandeja N1-APLICACIONES). */
public class CreadorIncidenciaAplicaciones extends CreadorIncidencia {

    @Override
    public Categoria categoria() {
        return Categoria.APLICACIONES;
    }

    @Override
    protected Incidencia crearProducto(DatosRegistro datos) {
        String sistemaAfectado = exigirDatoPropio(datos.sistemaAfectado(), "sistemaAfectado",
                "el sistema afectado");
        return new IncidenciaAplicaciones(datos, sistemaAfectado);
    }

    @Override
    protected String bandejaInicial() {
        return "N1-APLICACIONES";
    }
}
