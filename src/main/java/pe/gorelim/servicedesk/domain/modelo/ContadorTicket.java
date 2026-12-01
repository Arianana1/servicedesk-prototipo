package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Correlativo mensual del código de ticket INC-AAAAMM-NNNN (periodo = AAAAMM). */
@Entity
@Table(name = "contador_ticket")
public class ContadorTicket {

    @Id
    @Column(length = 6)
    private String periodo;

    @Column(nullable = false)
    private int ultimo;

    protected ContadorTicket() {
    }

    public ContadorTicket(String periodo) {
        this.periodo = periodo;
        this.ultimo = 0;
    }

    /** Avanza y devuelve el siguiente correlativo del periodo. */
    public int siguiente() {
        ultimo++;
        return ultimo;
    }

    public String getPeriodo() {
        return periodo;
    }

    public int getUltimo() {
        return ultimo;
    }
}
