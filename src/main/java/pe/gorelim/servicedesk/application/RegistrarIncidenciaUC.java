package pe.gorelim.servicedesk.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.gorelim.servicedesk.application.ValidadorRegistroIncidencia.EntradaValida;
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

/**
 * CU01 — Registrar incidencia (Figura 14). Coordina la validación, la creación por categoría, la
 * priorización, el vencimiento y la persistencia atómica de incidencia, ciclo, historial y aviso.
 */
@Service
public class RegistrarIncidenciaUC {

    private static final Logger log = LoggerFactory.getLogger(RegistrarIncidenciaUC.class);

    private final ValidadorRegistroIncidencia validador;
    private final ICatalogoRepositorio catalogo;
    private final RegistroCreadores creadores;
    private final IPriorizador priorizador;
    private final ICalendarioHabiles calendario;
    private final IGeneradorCodigo generadorCodigo;
    private final IIncidenciaRepositorio incidencias;
    private final IRegistroHistorialRepositorio historial;
    private final INotificacionRepositorio notificaciones;
    private final IReloj reloj;

    public RegistrarIncidenciaUC(ValidadorRegistroIncidencia validador, ICatalogoRepositorio catalogo,
                                 RegistroCreadores creadores, IPriorizador priorizador, ICalendarioHabiles calendario,
                                 IGeneradorCodigo generadorCodigo, IIncidenciaRepositorio incidencias,
                                 IRegistroHistorialRepositorio historial, INotificacionRepositorio notificaciones,
                                 IReloj reloj) {
        this.validador = validador;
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
    public RegistroResultado ejecutar(ComandoRegistro cmd) {
        EntradaValida entrada = validador.validar(cmd);
        DatosRegistro datos = new DatosRegistro(entrada.urgencia(), cmd.descripcion().strip(), cmd.codigoEquipo(),
                cmd.sistemaAfectado(), cmd.usuario());
        Incidencia incidencia = creadores.para(entrada.tipo().getCategoria())
                .construir(datos, entrada.tipo(), entrada.area());

        Prioridad prioridad = priorizador.calcular(entrada.tipo().getCriticidad(), entrada.urgencia());
        incidencia.asignarPrioridad(prioridad);
        PoliticaSla politica = catalogo.politica(prioridad);
        Instant ahora = reloj.ahora();
        Instant inicio = calendario.siguienteInstanteHabil(ahora);
        Instant vencimiento = calendario.sumarMinutosHabiles(inicio, politica.plazoMinutos());
        incidencia.registrar(generadorCodigo.siguiente(ahora), ahora);
        if (cmd.adjunto() != null) {
            byte[] contenido = cmd.adjunto().contenido();
            incidencia.adjuntar(new Adjunto(cmd.adjunto().nombre(), ValidadorAdjunto.tipoReal(contenido).orElseThrow(),
                    contenido));
        }
        CicloSla ciclo = incidencia.abrirCiclo(NivelSoporte.N1, inicio, vencimiento, politica.plazoMinutos());

        Incidencia guardada = incidencias.save(incidencia);
        historial.save(new RegistroHistorial(guardada.getId(), ciclo.getId(), TipoEvento.CREACION, null,
                guardada.getEstado(), null, NivelSoporte.N1, guardada.getRegistradoPor(), ahora,
                "Incidencia registrada en la bandeja " + guardada.getBandeja()));
        notificaciones.save(new Notificacion(guardada.getId(), guardada.getCodigo(), TipoEvento.CREACION,
                guardada.getBandeja(), "Nueva incidencia " + guardada.getCodigo() + " (" + prioridad + "), vence "
                + FormatoFecha.lima(vencimiento) + " (hora de Lima)", ahora));

        log.info("Incidencia {} registrada: prioridad {}, bandeja {}, vence {} (hora de Lima)",
                guardada.getCodigo(), prioridad, guardada.getBandeja(), FormatoFecha.lima(vencimiento));
        return new RegistroResultado(guardada.getCodigo(), entrada.tipo().getNombre(), guardada.categoria(),
                prioridad, guardada.getEstado(), guardada.getNivelActual(), guardada.getBandeja(), inicio, vencimiento);
    }
}
