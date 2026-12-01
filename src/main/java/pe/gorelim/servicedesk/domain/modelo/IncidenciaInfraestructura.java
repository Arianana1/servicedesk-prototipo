package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Producto concreto: incidencia de Infraestructura, con el código patrimonial o la ubicación del equipo. */
@Entity
@DiscriminatorValue("INFRAESTRUCTURA")
public class IncidenciaInfraestructura extends Incidencia {

    @Column(name = "codigo_equipo", length = 100)
    private String codigoEquipo;

    protected IncidenciaInfraestructura() {
    }

    public IncidenciaInfraestructura(String codigoEquipo) {
        this.codigoEquipo = codigoEquipo;
    }

    @Override
    public Categoria categoria() {
        return Categoria.INFRAESTRUCTURA;
    }

    @Override
    public String detalleCategoria() {
        return codigoEquipo;
    }

    public String getCodigoEquipo() {
        return codigoEquipo;
    }
}
