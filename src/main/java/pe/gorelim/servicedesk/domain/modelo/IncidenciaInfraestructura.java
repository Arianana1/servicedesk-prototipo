package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import pe.gorelim.servicedesk.domain.creacion.DatosRegistro;

/** Producto concreto: incidencia de Infraestructura, con el código patrimonial o la ubicación del equipo. */
@Entity
@DiscriminatorValue("INFRAESTRUCTURA")
public class IncidenciaInfraestructura extends Incidencia {

    @Column(name = "codigo_equipo", length = 100)
    private String codigoEquipo;

    protected IncidenciaInfraestructura() {
    }

    public IncidenciaInfraestructura(DatosRegistro datos, String codigoEquipo) {
        super(datos);
        this.codigoEquipo = codigoEquipo;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.INFRAESTRUCTURA;
    }

    @Override
    public String getDatoPropio() {
        return codigoEquipo;
    }

    public String getCodigoEquipo() {
        return codigoEquipo;
    }
}
