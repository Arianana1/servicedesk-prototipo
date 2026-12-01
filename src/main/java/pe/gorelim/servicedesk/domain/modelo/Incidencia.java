package pe.gorelim.servicedesk.domain.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import pe.gorelim.servicedesk.domain.creacion.DatosRegistro;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Raíz del agregado y producto abstracto del Factory Method. Las operaciones con intención
 * (abrirCiclo, escalarA) reemplazan un cambio de estado genérico y validan las transiciones.
 */
@Entity
@Table(name = "incidencia")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "categoria", length = 20)
public abstract class Incidencia {

    /** Estados desde los que procede el escalamiento por vencimiento (nota de la Figura 17). */
    private static final Set<EstadoTicket> ESCALABLES =
            EnumSet.of(EstadoTicket.ABIERTA, EstadoTicket.EN_PROCESO, EstadoTicket.REABIERTA, EstadoTicket.ESCALADA);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 16)
    private String codigo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_id", nullable = false)
    private TipoIncidencia tipo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "area_id", nullable = false)
    private AreaInstitucional area;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Urgencia urgencia;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Prioridad prioridad;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoTicket estado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NivelSoporte nivel;

    @Column(length = 40)
    private String bandeja;

    @Column(nullable = false, length = 60)
    private String solicitante;

    @Column(name = "registrada_en")
    private Instant registradaEn;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "adjunto_id")
    private Adjunto adjunto;

    @OneToMany(mappedBy = "incidencia", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CicloSla> ciclos = new ArrayList<>();

    protected Incidencia() {
    }

    protected Incidencia(DatosRegistro datos) {
        this.tipo = datos.tipo();
        this.area = datos.area();
        this.urgencia = datos.urgencia();
        this.descripcion = datos.descripcion();
        this.solicitante = datos.solicitante();
        this.estado = EstadoTicket.ABIERTA;
        this.nivel = NivelSoporte.N1;
    }

    /** Categoría del producto concreto. */
    public abstract Categoria getCategoria();

    /** Dato propio de la categoría (código de equipo o sistema afectado). */
    public abstract String getDatoPropio();

    /** Lo invoca el creador con la bandeja N1 de su categoría (solo una vez). */
    public void asignarBandejaInicial(String bandejaInicial) {
        if (this.bandeja != null) {
            throw new IllegalStateException("La bandeja inicial ya fue asignada");
        }
        this.bandeja = bandejaInicial;
    }

    /** Completa el registro con el código generado, la prioridad calculada y el instante de registro. */
    public void registrar(String codigo, Prioridad prioridad, Instant registradaEn) {
        if (this.codigo != null) {
            throw new IllegalStateException("La incidencia ya fue registrada con el código " + this.codigo);
        }
        this.codigo = codigo;
        this.prioridad = prioridad;
        this.registradaEn = registradaEn;
    }

    public void adjuntar(Adjunto adjunto) {
        this.adjunto = adjunto;
    }

    /** Abre un ciclo SLA del nivel dado; no puede coexistir con otro ciclo activo. */
    public CicloSla abrirCiclo(NivelSoporte nivelCiclo, Instant inicio, Instant vencimiento, int plazoMinutos) {
        if (cicloActivo().isPresent()) {
            throw new IllegalStateException("La incidencia " + codigo + " ya tiene un ciclo activo");
        }
        CicloSla ciclo = new CicloSla(this, nivelCiclo, inicio, vencimiento, plazoMinutos);
        ciclos.add(ciclo);
        return ciclo;
    }

    /** Transición por vencimiento (CU10): cambia nivel, bandeja y estado a Escalada. */
    public void escalarA(NivelSoporte destino, String bandejaDestino) {
        if (!ESCALABLES.contains(estado)) {
            throw new IllegalStateException("No se puede escalar una incidencia en estado " + estado);
        }
        this.nivel = destino;
        this.bandeja = bandejaDestino;
        this.estado = EstadoTicket.ESCALADA;
    }

    public boolean detieneSla() {
        return estado.detieneSla();
    }

    public Optional<CicloSla> cicloActivo() {
        return ciclos.stream().filter(CicloSla::estaActivo).findFirst();
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public TipoIncidencia getTipo() {
        return tipo;
    }

    public AreaInstitucional getArea() {
        return area;
    }

    public Urgencia getUrgencia() {
        return urgencia;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public EstadoTicket getEstado() {
        return estado;
    }

    public NivelSoporte getNivel() {
        return nivel;
    }

    public String getBandeja() {
        return bandeja;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public Instant getRegistradaEn() {
        return registradaEn;
    }

    public Optional<Adjunto> getAdjunto() {
        return Optional.ofNullable(adjunto);
    }

    public List<CicloSla> getCiclos() {
        return Collections.unmodifiableList(ciclos);
    }
}
