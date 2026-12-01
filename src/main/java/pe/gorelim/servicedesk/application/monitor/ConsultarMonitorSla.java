package pe.gorelim.servicedesk.application.monitor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.puertos.ICatalogoRepositorio;
import pe.gorelim.servicedesk.application.puertos.IIncidenciaRepositorio;
import pe.gorelim.servicedesk.application.puertos.INotificacionRepositorio;
import pe.gorelim.servicedesk.application.puertos.IRegistroHistorialRepositorio;
import pe.gorelim.servicedesk.application.puertos.IReloj;
import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Consulta de solo lectura que alimenta el Monitor SLA: hace observables, para los receptores de los avisos
 * (Técnicos N1 y N2 y Supervisor OTI), las postcondiciones de la regla CU09 (alerta) y de CU10 (escalamiento):
 * ciclo SLA vigente, historial y avisos. No modifica datos ni implementa casos de uso fuera del prototipo
 * (CU02–CU08 y CU11–CU14).
 */
@Service
public class ConsultarMonitorSla {

    private final IIncidenciaRepositorio incidencias;
    private final IRegistroHistorialRepositorio historial;
    private final INotificacionRepositorio notificaciones;
    private final ICatalogoRepositorio catalogo;
    private final ICalendarioHabiles calendario;
    private final IReloj reloj;

    public ConsultarMonitorSla(IIncidenciaRepositorio incidencias, IRegistroHistorialRepositorio historial,
                               INotificacionRepositorio notificaciones, ICatalogoRepositorio catalogo,
                               ICalendarioHabiles calendario, IReloj reloj) {
        this.incidencias = incidencias;
        this.historial = historial;
        this.notificaciones = notificaciones;
        this.catalogo = catalogo;
        this.calendario = calendario;
        this.reloj = reloj;
    }

    /** @param nivel si no es nulo, solo las incidencias cuyo nivel vigente es ese; si es nulo, todas */
    @Transactional(readOnly = true)
    public List<VistaIncidenciaSla> listar(NivelSoporte nivel) {
        Instant ahora = reloj.ahora();
        return incidencias.findAllByOrderByIdDesc().stream()
                .filter(incidencia -> nivel == null || nivel == incidencia.getNivelActual())
                .map(incidencia -> vista(incidencia, ahora))
                .toList();
    }

    private VistaIncidenciaSla vista(Incidencia incidencia, Instant ahora) {
        List<CicloSla> ciclos = incidencia.getCiclos();
        CicloSla ciclo = incidencia.cicloActivo().orElse(ciclos.get(ciclos.size() - 1));
        double umbral = catalogo.politica(incidencia.getPrioridad()).getPorcentajeAlerta();
        long consumidos = calendario.minutosHabilesEntre(ciclo.getInicio(), ahora);
        double consumo = consumidos * 100.0 / ciclo.getPlazoMinutos();
        Map<Long, NivelSoporte> nivelPorCiclo = ciclos.stream()
                .collect(Collectors.toMap(CicloSla::getId, CicloSla::getNivel));

        List<VistaEventoSla> eventos = historial.findByIncidenciaIdOrderByIdAsc(incidencia.getId()).stream()
                .map(registro -> new VistaEventoSla(registro.getTipoEvento(), FormatoFecha.lima(registro.getInstante()),
                        registro.getDetalle(), nivelPorCiclo.get(registro.getCicloId()), registro.getActor()))
                .toList();
        List<VistaAviso> avisos = notificaciones.findByIncidenciaIdOrderByIdAsc(incidencia.getId()).stream()
                .map(aviso -> new VistaAviso(aviso.getDestinatario(), aviso.getTipoEvento(), aviso.getMensaje(),
                        aviso.getEstado(), aviso.getIntentos(), FormatoFecha.lima(aviso.getCreadaEn()),
                        FormatoFecha.lima(aviso.getUltimoIntento())))
                .toList();

        return new VistaIncidenciaSla(incidencia.getCodigo(), incidencia.getTipo().getNombre(), incidencia.categoria(),
                incidencia.detalleCategoria(), incidencia.getArea().getNombre(), incidencia.getDescripcion(),
                incidencia.getRegistradoPor(), incidencia.getPrioridad(), incidencia.getEstado(), incidencia.getNivelActual(),
                incidencia.getBandeja(), FormatoFecha.lima(incidencia.getFechaRegistro()), ciclo.getNivel(),
                ciclos.indexOf(ciclo) + 1, ciclos.size(), FormatoFecha.lima(ciclo.getInicio()),
                FormatoFecha.lima(ciclo.getVencimiento()), ciclo.getPlazoMinutos(), consumidos, consumo, umbral,
                SemaforoSla.clasificar(ciclo, incidencia.detieneSla(), consumo, umbral), eventos, avisos);
    }
}
