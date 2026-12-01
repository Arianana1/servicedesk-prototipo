package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Producto concreto: incidencia de Aplicaciones, con el sistema afectado. */
@Entity
@DiscriminatorValue("APLICACIONES")
public class IncidenciaAplicaciones extends Incidencia {

    @Column(name = "sistema_afectado", length = 100)
    private String sistemaAfectado;

    protected IncidenciaAplicaciones() {
    }

    public IncidenciaAplicaciones(String sistemaAfectado) {
        this.sistemaAfectado = sistemaAfectado;
    }

    @Override
    public Categoria categoria() {
        return Categoria.APLICACIONES;
    }

    @Override
    public String detalleCategoria() {
        return sistemaAfectado;
    }

    public String getSistemaAfectado() {
        return sistemaAfectado;
    }
}
