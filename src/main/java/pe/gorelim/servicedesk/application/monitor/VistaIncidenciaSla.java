package pe.gorelim.servicedesk.application.monitor;

import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.EstadoTicket;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;

import java.util.List;

/** Fotografía de solo lectura de una incidencia y de su ciclo SLA vigente, para el Monitor SLA. */
public record VistaIncidenciaSla(
        String codigo,
        String tipo,
        Categoria categoria,
        String datoPropio,
        String area,
        String descripcion,
        String solicitante,
        Prioridad prioridad,
        EstadoTicket estado,
        NivelSoporte nivel,
        String bandeja,
        String registradaLima,
        NivelSoporte nivelCiclo,
        int numeroCiclo,
        int totalCiclos,
        String inicioCicloLima,
        String venceLima,
        long plazoMinutos,
        long minutosConsumidos,
        double consumo,
        double umbral,
        SemaforoSla semaforo,
        List<VistaEventoSla> eventos,
        List<VistaAviso> avisos) {

    /** Ancho de la barra de progreso (0–100). */
    public double consumoBarra() {
        return Math.min(100.0, Math.max(0.0, consumo));
    }

    public long minutosRestantes() {
        return Math.max(0, plazoMinutos - minutosConsumidos);
    }

    public long avisosPendientes() {
        return avisos.stream().filter(a -> a.estado().name().equals("PENDIENTE")).count();
    }
}
