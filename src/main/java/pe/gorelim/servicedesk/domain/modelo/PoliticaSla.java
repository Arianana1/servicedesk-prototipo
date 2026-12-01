package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Política SLA por prioridad (Tabla 4): plazo por ciclo en horas hábiles y porcentaje de alerta (D05). */
@Entity
@Table(name = "politica_sla")
public class PoliticaSla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 10)
    private Prioridad prioridad;

    @Column(name = "plazo_horas_habiles", nullable = false)
    private int plazoHorasHabiles;

    @Column(name = "porcentaje_alerta", nullable = false)
    private int porcentajeAlerta;

    protected PoliticaSla() {
    }

    public PoliticaSla(Prioridad prioridad, int plazoHorasHabiles, int porcentajeAlerta) {
        this.prioridad = prioridad;
        this.plazoHorasHabiles = plazoHorasHabiles;
        this.porcentajeAlerta = porcentajeAlerta;
    }

    /** Plazo del ciclo en minutos hábiles (granularidad del calendario). */
    public long plazoMinutos() {
        return plazoHorasHabiles * 60L;
    }

    public Long getId() {
        return id;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public int getPlazoHorasHabiles() {
        return plazoHorasHabiles;
    }

    /** Porcentaje de consumo a partir del cual se emite la alerta (80 % en el escenario). */
    public int getPorcentajeAlerta() {
        return porcentajeAlerta;
    }
}
