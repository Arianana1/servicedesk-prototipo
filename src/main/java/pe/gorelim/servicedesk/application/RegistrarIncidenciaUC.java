package pe.gorelim.servicedesk.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.gorelim.servicedesk.application.puertos.ICatalogoRepositorio;
import pe.gorelim.servicedesk.application.puertos.IGeneradorCodigo;
import pe.gorelim.servicedesk.application.puertos.IIncidenciaRepositorio;
import pe.gorelim.servicedesk.application.puertos.INotificacionRepositorio;
import pe.gorelim.servicedesk.application.puertos.IRegistroHistorialRepositorio;
import pe.gorelim.servicedesk.application.puertos.IReloj;
import pe.gorelim.servicedesk.domain.creacion.DatosRegistro;
import pe.gorelim.servicedesk.domain.creacion.RegistroCreadores;
import pe.gorelim.servicedesk.domain.modelo.Adjunto;
import pe.gorelim.servicedesk.domain.modelo.CicloSla;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.Notificacion;
import pe.gorelim.servicedesk.domain.modelo.PoliticaSla;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;
import pe.gorelim.servicedesk.domain.modelo.RegistroHistorial;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;
import pe.gorelim.servicedesk.domain.politicas.IPriorizador;
import pe.gorelim.servicedesk.domain.politicas.ValidadorAdjunto;

import java.time.Instant;
import java.util.Optional;

/**
 * CU01 — Registrar incidencia. Coordina la validación, la creación por categoría, la priorización,
 * el cálculo del vencimiento y la persistencia atómica de incidencia, ciclo, historial y aviso.
 */
@Service
public class RegistrarIncidenciaUC {

    private static final Logger log = LoggerFactory.getLogger(RegistrarIncidenciaUC.class);

    private final ValidadorRegistroIncidencia validador;
    private final ValidadorAdjunto validadorAdjunto;
    private final ICatalogoRepositorio catalogo;
    private final RegistroCreadores creadores;
    private final IPriorizador priorizador;
    private final ICalendarioHabiles calendario;
    private final IGeneradorCodigo generadorCodigo;
    private final IIncidenciaRepositorio incidencias;
    private final IRegistroHistorialRepositorio historial;
    private final INotificacionRepositorio notificaciones;
    private final IReloj reloj;

    public RegistrarIncidenciaUC(ValidadorRegistroIncidencia validador, ValidadorAdjunto validadorAdjunto,
                                 ICatalogoRepositorio catalogo, RegistroCreadores creadores,
                                 IPriorizador priorizador, ICalendarioHabiles calendario,
                                 IGeneradorCodigo generadorCodigo, IIncidenciaRepositorio incidencias,
                                 IRegistroHistorialRepositorio historial, INotificacionRepositorio notificaciones,
                                 IReloj reloj) {
        this.validador = validador;
        this.validadorAdjunto = validadorAdjunto;
        this.catalogo = catalogo;
        this.creadores = creadores;
        this.priorizador = priorizador;
        this.calendario = calendario;
        this.generadorCodigo = generadorCodigo;
        this.incidencias = incidencias;
        this.historial = historial;
        this.notificaciones = notificaciones;
        this.reloj = reloj;
    }

    @Transactional
    public RegistroResultado ejecutar(ComandoRegistro comando) {
        DatosRegistro datos = validador.validar(comando);
        Incidencia incidencia = creadores.para(datos.tipo().getCategoria()).construir(datos);

        Prioridad prioridad = priorizador.priorizar(datos.tipo().getCriticidad(), datos.urgencia());
        PoliticaSla politica = catalogo.politicaPara(prioridad)
                .orElseThrow(() -> new IllegalStateException("No hay política SLA para la prioridad " + prioridad));
        Instant ahora = reloj.ahora();
        Instant inicio = calendario.siguienteInstanteHabil(ahora);
        Instant vencimiento = calendario.sumarMinutosHabiles(inicio, politica.getPlazoMinutos());

        incidencia.registrar(generadorCodigo.siguienteCodigo(ahora), prioridad, ahora);
        Optional.ofNullable(comando.adjunto()).ifPresent(archivo -> incidencia.adjuntar(new Adjunto(
                archivo.nombre(), validadorAdjunto.tipoMime(archivo.contenido()), archivo.contenido())));
        CicloSla ciclo = incidencia.abrirCiclo(NivelSoporte.N1, inicio, vencimiento, politica.getPlazoMinutos());

        Incidencia guardada = incidencias.save(incidencia);
        historial.save(new RegistroHistorial(guardada.getId(), ciclo.getId(), TipoEvento.CREACION, ahora,
                "Incidencia registrada por " + guardada.getSolicitante() + " en la bandeja " + guardada.getBandeja()));
        notificaciones.save(new Notificacion(guardada.getId(), guardada.getBandeja(),
                "[" + guardada.getCodigo() + "] Nueva incidencia " + prioridad,
                "Se registró la incidencia " + guardada.getCodigo() + " (" + datos.tipo().getNombre()
                        + ") en la bandeja " + guardada.getBandeja() + ". Vence: " + FormatoFecha.lima(vencimiento) + ".",
                ahora));

        log.info("Incidencia {} registrada: prioridad {}, bandeja {}, vence {}",
                guardada.getCodigo(), prioridad, guardada.getBandeja(), FormatoFecha.lima(vencimiento));
        return new RegistroResultado(guardada.getCodigo(), datos.tipo().getNombre(), guardada.getCategoria(),
                prioridad, guardada.getEstado(), guardada.getNivel(), guardada.getBandeja(), inicio, vencimiento);
    }
}
