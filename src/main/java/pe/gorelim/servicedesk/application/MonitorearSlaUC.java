package pe.gorelim.servicedesk.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.gorelim.servicedesk.application.puertos.ICatalogoRepositorio;
import pe.gorelim.servicedesk.application.puertos.ICicloSlaRepositorio;
import pe.gorelim.servicedesk.application.puertos.IRegistroHistorialRepositorio;
import pe.gorelim.servicedesk.domain.eventos.EventoAlerta80;
import pe.gorelim.servicedesk.domain.eventos.PublicadorEventosSla;
import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.PoliticaSla;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;

import java.time.Instant;
import java.util.NoSuchElementException;

/**
 * Regla CU09 — Monitorear y notificar alerta SLA. Se ejecuta en la misma corrida del job, para los
 * ciclos en los que CU10 no produjo cambios. Intervalos: [0, umbral) sin alerta, [umbral, 100 %) alerta
 * única por ciclo, [100 %, ∞) sin alerta (prevalece CU10).
 */
@Service
public class MonitorearSlaUC {

    private static final Logger log = LoggerFactory.getLogger(MonitorearSlaUC.class);

    private final ICicloSlaRepositorio ciclos;
    private final IRegistroHistorialRepositorio historial;
    private final ICalendarioHabiles calendario;
    private final ICatalogoRepositorio catalogo;
    private final PublicadorEventosSla publicador;

    public MonitorearSlaUC(ICicloSlaRepositorio ciclos, IRegistroHistorialRepositorio historial,
                           ICalendarioHabiles calendario, ICatalogoRepositorio catalogo,
                           PublicadorEventosSla publicador) {
        this.ciclos = ciclos;
        this.historial = historial;
        this.calendario = calendario;
        this.catalogo = catalogo;
        this.publicador = publicador;
    }

    /** @return {@code true} si se emitió la alerta del ciclo. */
    @Transactional
    public boolean evaluar(Long cicloId, Instant ahora) {
        CicloSla ciclo = ciclos.findById(cicloId)
                .orElseThrow(() -> new NoSuchElementException("No existe el ciclo SLA " + cicloId));
        Incidencia incidencia = ciclo.getIncidencia();
        if (!ciclo.estaActivo() || incidencia.detieneSla()) {                   // M1
            return false;
        }
        PoliticaSla politica = catalogo.politicaPara(incidencia.getPrioridad())
                .orElseThrow(() -> new IllegalStateException("No hay política SLA para " + incidencia.getPrioridad()));
        double consumo = ciclo.consumo(calendario, ahora);
        if (consumo < politica.getUmbralAlerta() || consumo >= 100.0) {         // M2
            return false;
        }
        if (historial.existsByCicloIdAndTipoEvento(ciclo.getId(), TipoEvento.ALERTA_80)) {   // M3
            return false;
        }
        publicador.publicar(new EventoAlerta80(incidencia.getId(), incidencia.getCodigo(), ciclo.getId(), ahora,
                ciclo.getNivel(), incidencia.getBandeja(), consumo, ciclo.getVencimiento()));
        log.info("Incidencia {}: alerta SLA al {} % del ciclo {} (vence {})", incidencia.getCodigo(),
                Math.round(consumo * 10) / 10.0, ciclo.getNivel(), FormatoFecha.lima(ciclo.getVencimiento()));
        return true;
    }
}
