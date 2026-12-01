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

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Raíz del agregado y producto abstracto del Factory Method (Figuras 11 y 18). Las operaciones con
 * intención (abrirCiclo, escalarA) reemplazan un cambio de estado genérico y validan las transiciones.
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

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Prioridad prioridad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoTicket estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_actual", nullable = false, length = 20)
    private NivelSoporte nivelActual;

    @Column(length = 40)
    private String bandeja;

    @Column(name = "registrado_por", nullable = false, length = 60)
    private String registradoPor;

    @Column(name = "fecha_registro")
    private Instant fechaRegistro;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "adjunto_id")
    private Adjunto adjunto;

    @OneToMany(mappedBy = "incidencia", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CicloSla> ciclos = new ArrayList<>();

    /** Lo usan JPA y los productos concretos; los datos comunes se fijan con {@link #inicializar}. */
    protected Incidencia() {
    }

    /** Lo invoca el creador (Factory Method) con la bandeja N1 de su categoría. Deja la incidencia Abierta en N1. */
    public void inicializar(TipoIncidencia tipo, AreaInstitucional area, Urgencia urgencia, String descripcion,
                            String bandeja, String usuario) {
        if (this.estado != null) {
            throw new IllegalStateException("La incidencia ya fue inicializada");
        }
        this.tipo = tipo;
        this.area = area;
        this.urgencia = urgencia;
        this.descripcion = descripcion;
        this.bandeja = bandeja;
        this.registradoPor = usuario;
        this.estado = EstadoTicket.ABIERTA;
        this.nivelActual = NivelSoporte.N1;
    }

    /** Prioridad calculada por IPriorizador (Tabla 3). */
    public void asignarPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    /** Completa el registro con el código generado y el instante de registro. */
    public void registrar(String codigo, Instant fecha) {
        if (this.codigo != null) {
            throw new IllegalStateException("La incidencia ya fue registrada con el código " + this.codigo);
        }
        this.codigo = codigo;
        this.fechaRegistro = fecha;
    }

    /** Abre un ciclo SLA del nivel dado; no puede coexistir con otro ciclo activo. */
    public CicloSla abrirCiclo(NivelSoporte nivel, Instant inicio, Instant vencimiento, long plazoMin) {
        if (cicloActivo().isPresent()) {
            throw new IllegalStateException("La incidencia " + codigo + " ya tiene un ciclo activo");
        }
        CicloSla ciclo = new CicloSla(this, nivel, inicio, vencimiento, plazoMin);
        ciclos.add(ciclo);
        return ciclo;
    }

    public Optional<CicloSla> cicloActivo() {
        return ciclos.stream().filter(CicloSla::estaActivo).findFirst();
    }

    public void adjuntar(Adjunto adjunto) {
        this.adjunto = adjunto;
    }

    /** Transición por vencimiento (CU10): cambia nivel, bandeja y estado a Escalada. */
    public void escalarA(NivelSoporte destino, String bandeja) {
        if (!ESCALABLES.contains(estado)) {
            throw new IllegalStateException("No se puede escalar una incidencia en estado " + estado);
        }
        this.nivelActual = destino;
        this.bandeja = bandeja;
        this.estado = EstadoTicket.ESCALADA;
    }

    /** Solo los estados Resuelta y Cerrada detienen el cómputo del SLA. */
    public boolean detieneSla() {
        return estado.detieneSla();
    }

    /** Categoría del producto concreto. */
    public abstract Categoria categoria();

    /** Dato propio de la categoría (código de equipo o sistema afectado). */
    public abstract String detalleCategoria();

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

    public String getDescripcion() {
        return descripcion;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public EstadoTicket getEstado() {
        return estado;
    }

    public NivelSoporte getNivelActual() {
        return nivelActual;
    }

    public String getBandeja() {
        return bandeja;
    }

    public String getRegistradoPor() {
        return registradoPor;
    }

    public Instant getFechaRegistro() {
        return fechaRegistro;
    }

    public Optional<Adjunto> getAdjunto() {
        return Optional.ofNullable(adjunto);
    }

    public List<CicloSla> getCiclos() {
        return Collections.unmodifiableList(ciclos);
    }
}
