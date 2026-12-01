package pe.gorelim.servicedesk.portal;

import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.monitor.SemaforoSla;
import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.EstadoNotificacion;
import pe.gorelim.servicedesk.domain.modelo.EstadoTicket;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;
import pe.gorelim.servicedesk.domain.modelo.TipoEvento;

import java.util.EnumMap;
import java.util.Map;

/**
 * Vocabulario visual del portal (íconos Bootstrap Icons, colores y textos didácticos). Se usa desde las
 * plantillas como {@code ${@ui.iconoCategoria(...)}}. Solo presentación: no contiene reglas de negocio.
 */
@Component("ui")
public class Iconografia {

    /** Datos de presentación de un valor: ícono, clase de color, etiqueta y explicación. */
    public record Simbolo(String icono, String clase, String etiqueta, String ayuda) {
    }

    private static final Map<Categoria, Simbolo> CATEGORIAS = new EnumMap<>(Map.of(
            Categoria.INFRAESTRUCTURA, new Simbolo("bi-hdd-network", "categoria-infra", "Infraestructura",
                    "Redes, servidores, almacenamiento y periféricos. Exige el código patrimonial o la ubicación del equipo."),
            Categoria.APLICACIONES, new Simbolo("bi-window-desktop", "categoria-apps", "Aplicaciones",
                    "Sistemas institucionales, correo y accesos. Exige el sistema afectado.")));

    private static final Map<Prioridad, Simbolo> PRIORIDADES = new EnumMap<>(Map.of(
            Prioridad.CRITICA, new Simbolo("bi-exclamation-octagon-fill", "prioridad-critica", "Crítica",
                    "Plazo de 2 h hábiles por ciclo; alerta a 1 h 36 min (Tabla 4)."),
            Prioridad.ALTA, new Simbolo("bi-exclamation-triangle-fill", "prioridad-alta", "Alta",
                    "Plazo de 4 h hábiles por ciclo; alerta a 3 h 12 min (Tabla 4)."),
            Prioridad.MEDIA, new Simbolo("bi-info-circle-fill", "prioridad-media", "Media",
                    "Plazo de 8 h hábiles por ciclo; alerta a 6 h 24 min (Tabla 4)."),
            Prioridad.BAJA, new Simbolo("bi-arrow-down-circle", "prioridad-baja", "Baja",
                    "Plazo de 24 h hábiles por ciclo; alerta a 19 h 12 min (Tabla 4).")));

    private static final Map<TipoEvento, Simbolo> EVENTOS = new EnumMap<>(Map.of(
            TipoEvento.CREACION, new Simbolo("bi-plus-circle", "evento-creacion", "Creación · CU01",
                    "CU01: el ticket se registró con su primer ciclo SLA en la bandeja N1 de su categoría."),
            TipoEvento.ALERTA_80, new Simbolo("bi-bell-fill", "evento-alerta", "Alerta 80 % · CU09",
                    "Regla CU09: el consumo del ciclo alcanzó el umbral de la política; se avisa al grupo y al Supervisor."),
            TipoEvento.ESCALAMIENTO, new Simbolo("bi-arrow-up-right-circle-fill", "evento-escalamiento",
                    "Escalamiento · CU10",
                    "CU10: el ciclo venció; la cadena de niveles derivó el ticket y se abrió un ciclo nuevo con el plazo íntegro."),
            TipoEvento.VENCIMIENTO_FINAL, new Simbolo("bi-x-octagon-fill", "evento-final", "Vencimiento final · CU10",
                    "CU10 (FA3): venció el ciclo del Supervisor OTI; el incumplimiento se registra una sola vez.")));

    private static final Map<SemaforoSla, Simbolo> SEMAFOROS = new EnumMap<>(Map.of(
            SemaforoSla.EN_PLAZO, new Simbolo("bi-check-circle-fill", "sla-plazo", "En plazo",
                    "Consumo por debajo del umbral de alerta de la política SLA."),
            SemaforoSla.EN_ALERTA, new Simbolo("bi-bell-fill", "sla-alerta", "En alerta · CU09",
                    "El consumo alcanzó el umbral (80 %): la regla CU09 emite una alerta única por ciclo."),
            SemaforoSla.VENCIDO, new Simbolo("bi-hourglass-bottom", "sla-vencido", "Vencido · CU10",
                    "El ciclo llegó al 100 %: la siguiente ejecución del Planificador SLA lo escalará (CU10)."),
            SemaforoSla.INCUMPLIDO, new Simbolo("bi-x-octagon-fill", "sla-incumplido", "Incumplimiento final · CU10",
                    "Venció el ciclo del Supervisor OTI: no hay nivel superior y el ciclo deja de evaluarse."),
            SemaforoSla.DETENIDO, new Simbolo("bi-pause-circle-fill", "sla-detenido", "SLA detenido",
                    "La incidencia está resuelta o cerrada: su SLA no se computa.")));

    private static final Map<EstadoTicket, Simbolo> ESTADOS = new EnumMap<>(Map.of(
            EstadoTicket.ABIERTA, new Simbolo("bi-envelope-open", "estado-abierta", "Abierta", "Registrada, en la bandeja N1."),
            EstadoTicket.EN_PROCESO, new Simbolo("bi-gear", "estado-proceso", "En proceso", "En atención."),
            EstadoTicket.ESCALADA, new Simbolo("bi-arrow-up-right-square", "estado-escalada", "Escalada",
                    "Derivada automáticamente por vencimiento del SLA (CU10)."),
            EstadoTicket.REABIERTA, new Simbolo("bi-arrow-counterclockwise", "estado-abierta", "Reabierta", "Reabierta."),
            EstadoTicket.RESUELTA, new Simbolo("bi-check2-circle", "estado-cerrada", "Resuelta", "Resuelta."),
            EstadoTicket.CERRADA, new Simbolo("bi-lock", "estado-cerrada", "Cerrada", "Cerrada.")));

    private static final Map<NivelSoporte, Simbolo> NIVELES = new EnumMap<>(Map.of(
            NivelSoporte.N1, new Simbolo("bi-1-circle-fill", "nivel-n1", "N1", "Técnico N1 (primer nivel)."),
            NivelSoporte.N2, new Simbolo("bi-2-circle-fill", "nivel-n2", "N2", "Técnico N2 (especialista)."),
            NivelSoporte.SUPERVISOR_OTI, new Simbolo("bi-shield-fill-check", "nivel-sup", "Supervisor OTI",
                    "Último nivel de la cadena de escalamiento.")));

    private static final Map<EstadoNotificacion, Simbolo> AVISOS = new EnumMap<>(Map.of(
            EstadoNotificacion.PENDIENTE, new Simbolo("bi-clock-history", "aviso-pendiente", "Pendiente",
                    "Registrado en la misma transacción del evento; el despachador lo enviará (ADR-02)."),
            EstadoNotificacion.ENVIADA, new Simbolo("bi-send-check-fill", "aviso-enviado", "Enviado",
                    "Entregado por el canal simulado (log de la aplicación)."),
            EstadoNotificacion.FALLIDA, new Simbolo("bi-send-x-fill", "aviso-fallido", "Fallido",
                    "El canal falló en 3 intentos (MAX_INTENTOS).")));

    private static final Map<String, Simbolo> ROLES = Map.of(
            "USUARIO_FINAL", new Simbolo("bi-person-circle", "rol-usuario", "Usuario Final", "Registra incidencias (CU01)."),
            "TECNICO_N1", new Simbolo("bi-person-gear", "rol-tecnico", "Técnico N1", "Observa su bandeja N1."),
            "TECNICO_N2", new Simbolo("bi-person-gear", "rol-tecnico", "Técnico N2", "Observa su bandeja N2."),
            "SUPERVISOR_OTI", new Simbolo("bi-person-badge", "rol-supervisor", "Supervisor OTI",
                    "Observa todas las bandejas."));

    public Simbolo categoria(Categoria categoria) {
        return CATEGORIAS.get(categoria);
    }

    public Simbolo prioridad(Prioridad prioridad) {
        return PRIORIDADES.get(prioridad);
    }

    public Simbolo evento(TipoEvento tipoEvento) {
        return EVENTOS.get(tipoEvento);
    }

    public Simbolo semaforo(SemaforoSla semaforo) {
        return SEMAFOROS.get(semaforo);
    }

    public Simbolo estado(EstadoTicket estado) {
        return ESTADOS.get(estado);
    }

    public Simbolo nivel(NivelSoporte nivel) {
        return NIVELES.get(nivel);
    }

    public Simbolo aviso(EstadoNotificacion estado) {
        return AVISOS.get(estado);
    }

    public Simbolo rol(String rol) {
        return ROLES.get(rol);
    }

    /** Duración en minutos hábiles con formato legible («1 h 36 min»). */
    public String duracion(long minutos) {
        long horas = minutos / 60;
        long resto = minutos % 60;
        if (horas == 0) {
            return resto + " min";
        }
        return resto == 0 ? horas + " h" : horas + " h " + resto + " min";
    }

    /** Porcentaje con un decimal en formato peruano («79.2 %»). */
    public String porcentaje(double valor) {
        return String.format(java.util.Locale.forLanguageTag("es-PE"), "%.1f %%", valor);
    }
}
