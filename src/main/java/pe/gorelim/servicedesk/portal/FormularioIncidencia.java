package pe.gorelim.servicedesk.portal;

import org.springframework.web.multipart.MultipartFile;

/** Objeto de formulario del portal (respaldo de registrar.html). Los valores se conservan ante errores. */
public class FormularioIncidencia {

    private String tipoId;
    private String areaId;
    private String urgencia;
    private String descripcion;
    private String codigoEquipo;
    private String sistemaAfectado;
    private MultipartFile adjunto;

    public String getTipoId() {
        return tipoId;
    }

    public void setTipoId(String tipoId) {
        this.tipoId = tipoId;
    }

    public String getAreaId() {
        return areaId;
    }

    public void setAreaId(String areaId) {
        this.areaId = areaId;
    }

    public String getUrgencia() {
        return urgencia;
    }

    public void setUrgencia(String urgencia) {
        this.urgencia = urgencia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCodigoEquipo() {
        return codigoEquipo;
    }

    public void setCodigoEquipo(String codigoEquipo) {
        this.codigoEquipo = codigoEquipo;
    }

    public String getSistemaAfectado() {
        return sistemaAfectado;
    }

    public void setSistemaAfectado(String sistemaAfectado) {
        this.sistemaAfectado = sistemaAfectado;
    }

    public MultipartFile getAdjunto() {
        return adjunto;
    }

    public void setAdjunto(MultipartFile adjunto) {
        this.adjunto = adjunto;
    }
}
