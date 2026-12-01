package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/** Evidencia adjunta a la incidencia (0..1); su ciclo de vida depende de la incidencia. */
@Entity
@Table(name = "adjunto")
public class Adjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String nombre;

    @Column(name = "tipo_mime", nullable = false, length = 40)
    private String tipoMime;

    @Column(nullable = false)
    private long tamanio;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false)
    private byte[] contenido;

    protected Adjunto() {
    }

    public Adjunto(String nombre, String tipoMime, byte[] contenido) {
        this.nombre = nombre;
        this.tipoMime = tipoMime;
        this.contenido = contenido.clone();
        this.tamanio = contenido.length;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipoMime() {
        return tipoMime;
    }

    public long getTamanio() {
        return tamanio;
    }

    public byte[] getContenido() {
        return contenido.clone();
    }
}
