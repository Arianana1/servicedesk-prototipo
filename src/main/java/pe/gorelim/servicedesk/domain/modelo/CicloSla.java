package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;

import java.time.Instant;

/**
 * Ciclo SLA de un nivel de soporte. Cada escalamiento cierra el ciclo vigente y abre uno nuevo
 * con el plazo íntegro desde el vencimiento teórico del anterior.
 */
@Entity
@Table(name = "ciclo_sla")
public class CicloSla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidencia_id", nullable = false)
    private Incidencia incidencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NivelSoporte nivel;

    @Column(nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private Instant vencimiento;

    @Column(name = "plazo_minutos", nullable = false)
    private long plazoMinutos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoCiclo estado;

    protected CicloSla() {
    }

    CicloSla(Incidencia incidencia, NivelSoporte nivel, Instant inicio, Instant vencimiento, long plazoMinutos) {
        if (plazoMinutos <= 0) {
            throw new IllegalArgumentException("El plazo del ciclo debe ser positivo");
        }
        this.incidencia = incidencia;
        this.nivel = nivel;
        this.inicio = inicio;
        this.vencimiento = vencimiento;
        this.plazoMinutos = plazoMinutos;
        this.estado = EstadoCiclo.ACTIVO;
    }

    public boolean estaActivo() {
        return estado == EstadoCiclo.ACTIVO;
    }

    /** Porcentaje del plazo consumido en minutos hábiles hasta el instante dado. */
    public double consumo(ICalendarioHabiles calendario, Instant ahora) {
        long consumidos = calendario.minutosHabilesEntre(inicio, ahora);
        return consumidos * 100.0 / plazoMinutos;
    }

    /** FA1 de CU10: la incidencia se resolvió o cerró. */
    public void cerrarPorResolucion() {
        exigirActivo();
        estado = EstadoCiclo.CERRADO;
    }

    /** Paso 4 de CU10: el ciclo venció y la incidencia se escala. */
    public void cerrarPorVencimiento() {
        exigirActivo();
        estado = EstadoCiclo.VENCIDO;
    }

    /** FA3 de CU10: venció el ciclo del último nivel; deja de evaluarse. */
    public void marcarVencimientoFinal() {
        exigirActivo();
        estado = EstadoCiclo.VENCIDO_FINAL;
    }

    private void exigirActivo() {
        if (!estaActivo()) {
            throw new IllegalStateException("El ciclo " + id + " no está activo (" + estado + ")");
        }
    }

    public Long getId() {
        return id;
    }

    public Incidencia getIncidencia() {
        return incidencia;
    }

    public NivelSoporte getNivel() {
        return nivel;
    }

    public Instant getInicio() {
        return inicio;
    }

    public Instant getVencimiento() {
        return vencimiento;
    }

    public long getPlazoMinutos() {
        return plazoMinutos;
    }

    public EstadoCiclo getEstado() {
        return estado;
    }
}
