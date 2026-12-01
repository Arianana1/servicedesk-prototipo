package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * Evento del historial (solo anexión, RNF06). La restricción única (ciclo, tipo de evento)
 * impide registrar dos veces el mismo evento de un ciclo (ADR-04).
 */
@Entity
@Table(name = "registro_historial",
        uniqueConstraints = @UniqueConstraint(name = "uk_historial_ciclo_evento",
                columnNames = {"ciclo_id", "tipo_evento"}))
public class RegistroHistorial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incidencia_id", nullable = false)
    private Long incidenciaId;

    @Column(name = "ciclo_id", nullable = false)
    private Long cicloId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false, length = 20)
    private TipoEvento tipoEvento;

    @Column(nullable = false)
    private Instant instante;

    @Column(length = 500)
    private String detalle;

    protected RegistroHistorial() {
    }

    public RegistroHistorial(Long incidenciaId, Long cicloId, TipoEvento tipoEvento, Instant instante, String detalle) {
        this.incidenciaId = incidenciaId;
        this.cicloId = cicloId;
        this.tipoEvento = tipoEvento;
        this.instante = instante;
        this.detalle = detalle;
    }

    public Long getId() {
        return id;
    }

    public Long getIncidenciaId() {
        return incidenciaId;
    }

    public Long getCicloId() {
        return cicloId;
    }

    public TipoEvento getTipoEvento() {
        return tipoEvento;
    }

    public Instant getInstante() {
        return instante;
    }

    public String getDetalle() {
        return detalle;
    }
}
