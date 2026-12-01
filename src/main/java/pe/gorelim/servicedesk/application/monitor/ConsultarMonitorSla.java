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
import pe.gorelim.servicedesk.domain.modelo.PoliticaSla;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Consulta de solo lectura que alimenta el Monitor SLA del prototipo: hace visibles los efectos de
 * CU01 (registro), de la regla CU09 (alerta) y de CU10 (escalamiento). No modifica ningún dato y no
 * implementa la atención de incidencias (CU02–CU08 y CU11–CU14 están fuera del prototipo).
 */
@Service
public class ConsultarMonitorSla {

    private static final double UMBRAL_POR_DEFECTO = 80.0;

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

    /**
     * @param solicitante si no es nulo, solo las incidencias de ese usuario
     * @param nivel       si no es nulo, solo las incidencias cuyo nivel vigente es ese
     */
    @Transactional(readOnly = true)
    public List<VistaIncidenciaSla> listar(String solicitante, NivelSoporte nivel) {
        Instant ahora = reloj.ahora();
        return incidencias.findAllByOrderByIdDesc().stream()
                .filter(incidencia -> solicitante == null || solicitante.equals(incidencia.getSolicitante()))
                .filter(incidencia -> nivel == null || nivel == incidencia.getNivel())
                .map(incidencia -> vista(incidencia, ahora))
                .toList();
    }

    private VistaIncidenciaSla vista(Incidencia incidencia, Instant ahora) {
        List<CicloSla> ciclos = incidencia.getCiclos();
        CicloSla ciclo = incidencia.cicloActivo().orElse(ciclos.get(ciclos.size() - 1));
        double umbral = catalogo.politicaPara(incidencia.getPrioridad())
                .map(PoliticaSla::getUmbralAlerta).orElse(UMBRAL_POR_DEFECTO);
        long consumidos = calendario.minutosHabilesEntre(ciclo.getInicio(), ahora);
        double consumo = consumidos * 100.0 / ciclo.getPlazoMinutos();
        Map<Long, NivelSoporte> nivelPorCiclo = ciclos.stream()
                .collect(Collectors.toMap(CicloSla::getId, CicloSla::getNivel));

        List<VistaEventoSla> eventos = historial.findByIncidenciaIdOrderByIdAsc(incidencia.getId()).stream()
                .map(registro -> new VistaEventoSla(registro.getTipoEvento(), FormatoFecha.limaCorto(registro.getInstante()),
                        registro.getDetalle(), nivelPorCiclo.get(registro.getCicloId())))
                .toList();
        List<VistaAviso> avisos = notificaciones.findByIncidenciaIdOrderByIdAsc(incidencia.getId()).stream()
                .map(aviso -> new VistaAviso(aviso.getDestinatario(), aviso.getAsunto(), aviso.getMensaje(),
                        aviso.getEstado(), aviso.getIntentos(), FormatoFecha.limaCorto(aviso.getCreadaEn()),
                        FormatoFecha.limaCorto(aviso.getEnviadaEn())))
                .toList();

        return new VistaIncidenciaSla(incidencia.getCodigo(), incidencia.getTipo().getNombre(), incidencia.getCategoria(),
                incidencia.getDatoPropio(), incidencia.getArea().getNombre(), incidencia.getDescripcion(),
                incidencia.getSolicitante(), incidencia.getPrioridad(), incidencia.getEstado(), incidencia.getNivel(),
                incidencia.getBandeja(), FormatoFecha.limaCorto(incidencia.getRegistradaEn()), ciclo.getNivel(),
                ciclos.indexOf(ciclo) + 1, ciclos.size(), FormatoFecha.limaCorto(ciclo.getInicio()),
                FormatoFecha.limaCorto(ciclo.getVencimiento()), ciclo.getPlazoMinutos(), consumidos, consumo, umbral,
                SemaforoSla.clasificar(ciclo, incidencia.detieneSla(), consumo, umbral), eventos, avisos);
    }
}
