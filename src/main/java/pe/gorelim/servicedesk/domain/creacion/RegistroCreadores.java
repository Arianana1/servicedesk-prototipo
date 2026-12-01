package pe.gorelim.servicedesk.domain.creacion;

import pe.gorelim.servicedesk.domain.modelo.Categoria;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Mapa categoría → creador. Recibe los creadores ya construidos (agregación) y solo los selecciona;
 * agregar una categoría no exige modificar el caso de uso (OCP).
 */
public class RegistroCreadores {

    private final Map<Categoria, CreadorIncidencia> creadores = new EnumMap<>(Categoria.class);

    public RegistroCreadores(Collection<? extends CreadorIncidencia> creadores) {
        creadores.forEach(creador -> this.creadores.put(creador.categoria(), creador));
    }

    public CreadorIncidencia para(Categoria categoria) {
        return Optional.ofNullable(creadores.get(categoria))
                .orElseThrow(() -> new IllegalArgumentException("No hay creador para la categoría " + categoria));
    }
}
