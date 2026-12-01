package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Política SLA por prioridad (Tabla 4): plazo por ciclo en minutos hábiles y umbral de alerta (D05). */
@Entity
@Table(name = "politica_sla")
public class PoliticaSla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 10)
    private Prioridad prioridad;

    @Column(name = "plazo_minutos", nullable = false)
    private int plazoMinutos;

    @Column(name = "umbral_alerta", nullable = false)
    private double umbralAlerta;

    protected PoliticaSla() {
    }

    public PoliticaSla(Prioridad prioridad, int plazoMinutos, double umbralAlerta) {
        this.prioridad = prioridad;
        this.plazoMinutos = plazoMinutos;
        this.umbralAlerta = umbralAlerta;
    }

    public Long getId() {
        return id;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public int getPlazoMinutos() {
        return plazoMinutos;
    }

    /** Porcentaje de consumo a partir del cual se emite la alerta (80 % en el escenario). */
    public double getUmbralAlerta() {
        return umbralAlerta;
    }
}
