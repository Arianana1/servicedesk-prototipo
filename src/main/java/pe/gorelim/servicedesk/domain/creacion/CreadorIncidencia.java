package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.excepciones.ValidacionException;
import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;

/**
 * Creador abstracto del Factory Method: fija la secuencia común en {@link #construir(DatosRegistro)}
 * y delega en {@link #crearProducto(DatosRegistro)} y {@link #bandejaInicial()}.
 */
public abstract class CreadorIncidencia {

    static final int LONGITUD_MAXIMA_DATO_PROPIO = 100;

    public final Incidencia construir(DatosRegistro datos) {
        if (datos.tipo().getCategoria() != categoria()) {
            throw new IllegalArgumentException("El tipo «" + datos.tipo().getNombre()
                    + "» no pertenece a la categoría " + categoria());
        }
        Incidencia incidencia = crearProducto(datos);
        incidencia.asignarBandejaInicial(bandejaInicial());
        return incidencia;
    }

    /** Categoría que atiende este creador (clave en {@link RegistroCreadores}). */
    public abstract Categoria categoria();

    /** Método fábrica: cada creador concreto instancia su producto y exige su dato propio. */
    protected abstract Incidencia crearProducto(DatosRegistro datos);

    /** Bandeja N1 de la categoría. */
    protected abstract String bandejaInicial();

    /** Exige el dato propio de la categoría (segundo paso de la validación, FE1). */
    protected static String exigirDatoPropio(String valor, String campo, String descripcion) {
        if (valor == null || valor.isBlank()) {
            throw ValidacionException.deCampo(campo, "Ingrese " + descripcion + ".");
        }
        String limpio = valor.strip();
        if (limpio.length() > LONGITUD_MAXIMA_DATO_PROPIO) {
            throw ValidacionException.deCampo(campo,
                    "El campo admite como máximo " + LONGITUD_MAXIMA_DATO_PROPIO + " caracteres.");
        }
        return limpio;
    }
}
