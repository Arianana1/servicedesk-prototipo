package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Aviso pendiente registrado en la misma transacción que el evento y despachado después
 * (ADR-02, entrega «al menos una vez»), con un máximo de {@link #MAX_INTENTOS} intentos.
 */
@Entity
@Table(name = "notificacion")
public class Notificacion {

    public static final int MAX_INTENTOS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incidencia_id", nullable = false)
    private Long incidenciaId;

    @Column(name = "codigo_ticket", nullable = false, length = 16)
    private String codigoTicket;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false, length = 20)
    private TipoEvento tipoEvento;

    @Column(nullable = false, length = 60)
    private String destinatario;

    @Column(nullable = false, length = 1000)
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoNotificacion estado;

    @Column(nullable = false)
    private int intentos;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    @Column(name = "ultimo_intento")
    private Instant ultimoIntento;

    protected Notificacion() {
    }

    public Notificacion(Long incidenciaId, String codigoTicket, TipoEvento tipoEvento, String destinatario,
                        String mensaje, Instant creadaEn) {
        this.incidenciaId = incidenciaId;
        this.codigoTicket = codigoTicket;
        this.tipoEvento = tipoEvento;
        this.destinatario = destinatario;
        this.mensaje = mensaje;
        this.creadaEn = creadaEn;
        this.estado = EstadoNotificacion.PENDIENTE;
        this.intentos = 0;
    }

    public void marcarEnviada(Instant t) {
        exigirPendiente();
        intentos++;
        ultimoIntento = t;
        estado = EstadoNotificacion.ENVIADA;
    }

    /** Registra un intento fallido; al llegar a MAX_INTENTOS el aviso queda FALLIDA. */
    public void registrarFallo(Instant t) {
        exigirPendiente();
        intentos++;
        ultimoIntento = t;
        estado = intentos >= MAX_INTENTOS ? EstadoNotificacion.FALLIDA : EstadoNotificacion.PENDIENTE;
    }

    private void exigirPendiente() {
        if (estado != EstadoNotificacion.PENDIENTE) {
            throw new IllegalStateException("La notificación " + id + " no está pendiente (" + estado + ")");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getIncidenciaId() {
        return incidenciaId;
    }

    public String getCodigoTicket() {
        return codigoTicket;
    }

    public TipoEvento getTipoEvento() {
        return tipoEvento;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public String getMensaje() {
        return mensaje;
    }

    public EstadoNotificacion getEstado() {
        return estado;
    }

    public int getIntentos() {
        return intentos;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }

    public Instant getUltimoIntento() {
        return ultimoIntento;
    }
}
