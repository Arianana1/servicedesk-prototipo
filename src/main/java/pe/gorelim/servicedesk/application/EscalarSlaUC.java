package pe.gorelim.servicedesk.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.gorelim.servicedesk.application.puertos.ICicloSlaRepositorio;
import pe.gorelim.servicedesk.application.puertos.IRegistroHistorialRepositorio;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorNivel;
import pe.gorelim.servicedesk.domain.derivacion.ResultadoDerivacion;
import pe.gorelim.servicedesk.domain.eventos.EventoEscalamiento;
import pe.gorelim.servicedesk.domain.eventos.EventoVencimientoFinal;
import pe.gorelim.servicedesk.domain.eventos.PublicadorEventosSla;
import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.EstadoTicket;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;

import java.time.Instant;
import java.util.NoSuchElementException;

/** CU10 — Escalar incidencia automáticamente por SLA (Figura 15). Cada ciclo se evalúa en su propia transacción. */
@Service
public class EscalarSlaUC {

    private static final Logger log = LoggerFactory.getLogger(EscalarSlaUC.class);

    private final ICicloSlaRepositorio ciclos;
    private final IRegistroHistorialRepositorio historial;
    private final ICalendarioHabiles calendario;
    private final ManejadorNivel cadenaNiveles;
    private final PublicadorEventosSla publicador;

    public EscalarSlaUC(ICicloSlaRepositorio ciclos, IRegistroHistorialRepositorio historial,
                        ICalendarioHabiles calendario, ManejadorNivel cadenaNiveles,
                        PublicadorEventosSla publicador) {
        this.ciclos = ciclos;
        this.historial = historial;
        this.calendario = calendario;
        this.cadenaNiveles = cadenaNiveles;
        this.publicador = publicador;
    }

    @Transactional
    public ResultadoEscalamiento evaluar(Long cicloId, Instant ahora) {
        CicloSla ciclo = ciclos.findById(cicloId)
                .orElseThrow(() -> new NoSuchElementException("No existe el ciclo SLA " + cicloId));
        if (!ciclo.estaActivo()) {                                              // D1
            return ResultadoEscalamiento.SIN_CAMBIO;
        }
        Incidencia incidencia = ciclo.getIncidencia();
        if (incidencia.detieneSla()) {                                          // D2
            ciclo.cerrarPorResolucion();
            return ResultadoEscalamiento.CICLO_CERRADO;
        }
        if (ciclo.consumo(calendario, ahora) < 100.0) {                         // D3
            return ResultadoEscalamiento.SIN_CAMBIO;
        }
        if (yaProcesado(ciclo)) {                                               // D4
            return ResultadoEscalamiento.SIN_CAMBIO;
        }
        ResultadoDerivacion derivacion = cadenaNiveles.derivar(ciclo.getNivel());
        if (derivacion.esTerminal()) {                                          // D5
            ciclo.marcarVencimientoFinal();
            publicador.publicar(new EventoVencimientoFinal(incidencia, ciclo, ahora));
            log.warn("Incidencia {}: incumplimiento final del SLA (venció el ciclo del Supervisor OTI)",
                    incidencia.getCodigo());
            return ResultadoEscalamiento.VENCIMIENTO_FINAL;
        }

        NivelSoporte origen = ciclo.getNivel();
        String bandejaOrigen = incidencia.getBandeja();
        EstadoTicket estadoAnterior = incidencia.getEstado();
        NivelSoporte destino = derivacion.destino();

        ciclo.cerrarPorVencimiento();
        incidencia.escalarA(destino, derivacion.bandejaDestino());
        Instant inicioNuevo = calendario.siguienteInstanteHabil(ciclo.getVencimiento());
        Instant vencimientoNuevo = calendario.sumarMinutosHabiles(inicioNuevo, ciclo.getPlazoMinutos());
        CicloSla cicloNuevo = incidencia.abrirCiclo(destino, inicioNuevo, vencimientoNuevo, ciclo.getPlazoMinutos());
        publicador.publicar(new EventoEscalamiento(incidencia, ciclo, ahora, cicloNuevo, origen, destino, bandejaOrigen,
                estadoAnterior));
        log.info("Incidencia {} escalada de {} a {}; nuevo vencimiento {} (hora de Lima)",
                incidencia.getCodigo(), origen, destino, FormatoFecha.lima(vencimientoNuevo));
        return ResultadoEscalamiento.ESCALADO;
    }

    private boolean yaProcesado(CicloSla ciclo) {
        return historial.existsByCicloIdAndTipoEvento(ciclo.getId(), TipoEvento.ESCALAMIENTO)
                || historial.existsByCicloIdAndTipoEvento(ciclo.getId(), TipoEvento.VENCIMIENTO_FINAL);
    }
}
