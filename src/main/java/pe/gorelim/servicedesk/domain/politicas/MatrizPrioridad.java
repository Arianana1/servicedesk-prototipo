package pe.gorelim.servicedesk.domain.politicas;

import pe.gorelim.servicedesk.domain.modelo.Criticidad;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;
import pe.gorelim.servicedesk.domain.modelo.Urgencia;

import java.util.EnumMap;
import java.util.Map;

/** Matriz de prioridad criticidad × urgencia (Tabla 3). */
public class MatrizPrioridad implements IPriorizador {

    private final Map<Criticidad, Map<Urgencia, Prioridad>> matriz = new EnumMap<>(Criticidad.class);

    public MatrizPrioridad() {
        fila(Criticidad.ALTA, Prioridad.CRITICA, Prioridad.ALTA, Prioridad.MEDIA);
        fila(Criticidad.MEDIA, Prioridad.ALTA, Prioridad.MEDIA, Prioridad.BAJA);
        fila(Criticidad.BAJA, Prioridad.MEDIA, Prioridad.BAJA, Prioridad.BAJA);
    }

    private void fila(Criticidad criticidad, Prioridad urgenciaAlta, Prioridad urgenciaMedia, Prioridad urgenciaBaja) {
        Map<Urgencia, Prioridad> columnas = new EnumMap<>(Urgencia.class);
        columnas.put(Urgencia.ALTA, urgenciaAlta);
        columnas.put(Urgencia.MEDIA, urgenciaMedia);
        columnas.put(Urgencia.BAJA, urgenciaBaja);
        matriz.put(criticidad, columnas);
    }

    @Override
    public Prioridad priorizar(Criticidad criticidad, Urgencia urgencia) {
        return matriz.get(criticidad).get(urgencia);
    }
}
