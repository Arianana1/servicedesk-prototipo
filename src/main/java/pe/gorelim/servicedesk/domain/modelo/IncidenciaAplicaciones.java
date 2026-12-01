package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import pe.gorelim.servicedesk.domain.creacion.DatosRegistro;

/** Producto concreto: incidencia de Aplicaciones, con el sistema afectado. */
@Entity
@DiscriminatorValue("APLICACIONES")
public class IncidenciaAplicaciones extends Incidencia {

    @Column(name = "sistema_afectado", length = 100)
    private String sistemaAfectado;

    protected IncidenciaAplicaciones() {
    }

    public IncidenciaAplicaciones(DatosRegistro datos, String sistemaAfectado) {
        super(datos);
        this.sistemaAfectado = sistemaAfectado;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.APLICACIONES;
    }

    @Override
    public String getDatoPropio() {
        return sistemaAfectado;
    }

    public String getSistemaAfectado() {
        return sistemaAfectado;
    }
}
