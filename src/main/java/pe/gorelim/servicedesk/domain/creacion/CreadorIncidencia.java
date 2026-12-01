package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.modelo.AreaInstitucional;
import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.TipoIncidencia;

/**
 * Creador abstracto del Factory Method (Figura 18): fija la secuencia común en {@link #construir}
 * y delega en {@link #crearProducto} y {@link #bandejaInicial()}.
 */
public abstract class CreadorIncidencia {

    /** Método plantilla {leaf}: valida la categoría, crea el producto concreto y lo inicializa. */
    public final Incidencia construir(DatosRegistro datos, TipoIncidencia tipo, AreaInstitucional area) {
        if (tipo.getCategoria() != categoria()) {
            throw new IllegalArgumentException("El tipo «" + tipo.getNombre()
                    + "» no pertenece a la categoría " + categoria());
        }
        Incidencia incidencia = crearProducto(datos);
        incidencia.inicializar(tipo, area, datos.urgencia(), datos.descripcion(), bandejaInicial(),
                datos.registradoPor());
        return incidencia;
    }

    /** Método fábrica: cada creador concreto instancia su producto y exige su dato propio. */
    protected abstract Incidencia crearProducto(DatosRegistro datos);

    /** Bandeja N1 de la categoría. */
    protected abstract String bandejaInicial();

    /** Categoría que atiende este creador (clave en {@link RegistroCreadores}). */
    public abstract Categoria categoria();

    protected static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
