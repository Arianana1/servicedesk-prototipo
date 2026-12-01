package pe.gorelim.servicedesk.cajablanca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.gorelim.servicedesk.domain.creacion.CreadorIncidenciaAplicaciones;
import pe.gorelim.servicedesk.domain.creacion.CreadorIncidenciaInfraestructura;
import pe.gorelim.servicedesk.domain.creacion.DatosRegistro;
import pe.gorelim.servicedesk.domain.creacion.RegistroCreadores;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorN1;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorN2;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorNivel;
import pe.gorelim.servicedesk.domain.derivacion.ManejadorSupervisor;
import pe.gorelim.servicedesk.domain.derivacion.ResultadoDerivacion;
import pe.gorelim.servicedesk.domain.excepciones.ValidacionException;
import pe.gorelim.servicedesk.domain.modelo.AreaInstitucional;
import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.Criticidad;
import pe.gorelim.servicedesk.domain.modelo.EstadoTicket;
import pe.gorelim.servicedesk.domain.modelo.Incidencia;
import pe.gorelim.servicedesk.domain.modelo.IncidenciaAplicaciones;
import pe.gorelim.servicedesk.domain.modelo.IncidenciaInfraestructura;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.TipoIncidencia;
import pe.gorelim.servicedesk.domain.modelo.Urgencia;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas unitarias de los patrones: Factory Method (FM1, FM2, CB14, CB15) y Chain of Responsibility (CR1–CR3, CB13). */
class PatronesTest {

    private static final TipoIncidencia CAIDA_DE_RED =
            new TipoIncidencia(1L, "Caída de red", Criticidad.ALTA, Categoria.INFRAESTRUCTURA);
    private static final TipoIncidencia ERROR_SISTEMA =
            new TipoIncidencia(4L, "Error en sistema institucional", Criticidad.MEDIA, Categoria.APLICACIONES);
    private static final AreaInstitucional LOGISTICA = new AreaInstitucional(3L, "Logística");

    private final RegistroCreadores creadores = new RegistroCreadores(
            List.of(new CreadorIncidenciaInfraestructura(), new CreadorIncidenciaAplicaciones()));

    private static DatosRegistro datos(String codigoEquipo, String sistemaAfectado) {
        return new DatosRegistro(Urgencia.ALTA, "Descripción de prueba suficiente", codigoEquipo, sistemaAfectado,
                "ufinal");
    }

    private static ManejadorNivel cadenaCompleta() {
        ManejadorNivel primero = new ManejadorN1();
        primero.enlazar(new ManejadorN2()).enlazar(new ManejadorSupervisor());
        return primero;
    }

    @Test
    @DisplayName("FM1 Factory Method: categoría Infraestructura → IncidenciaInfraestructura en N1-INFRAESTRUCTURA")
    void fm1() {
        Incidencia incidencia = creadores.para(Categoria.INFRAESTRUCTURA)
                .construir(datos("PAT-00123", null), CAIDA_DE_RED, LOGISTICA);

        assertThat(incidencia).isInstanceOf(IncidenciaInfraestructura.class);
        assertThat(incidencia.getBandeja()).isEqualTo("N1-INFRAESTRUCTURA");
        assertThat(incidencia.detalleCategoria()).isEqualTo("PAT-00123");
        assertThat(incidencia.getEstado()).isEqualTo(EstadoTicket.ABIERTA);
        assertThat(incidencia.getNivelActual()).isEqualTo(NivelSoporte.N1);
        assertThat(incidencia.getRegistradoPor()).isEqualTo("ufinal");
    }

    @Test
    @DisplayName("FM2 Factory Method: categoría Aplicaciones → IncidenciaAplicaciones en N1-APLICACIONES")
    void fm2() {
        Incidencia incidencia = creadores.para(Categoria.APLICACIONES)
                .construir(datos(null, "Sistema de Planillas"), ERROR_SISTEMA, LOGISTICA);

        assertThat(incidencia).isInstanceOf(IncidenciaAplicaciones.class);
        assertThat(incidencia.getBandeja()).isEqualTo("N1-APLICACIONES");
        assertThat(incidencia.detalleCategoria()).isEqualTo("Sistema de Planillas");
    }

    @Test
    @DisplayName("CB14 CreadorIncidencia: Infraestructura sin código de equipo → ValidacionException")
    void cb14() {
        assertThatThrownBy(() -> creadores.para(Categoria.INFRAESTRUCTURA)
                .construir(datos("  ", null), CAIDA_DE_RED, LOGISTICA))
                .isInstanceOf(ValidacionException.class)
                .satisfies(e -> assertThat(((ValidacionException) e).comoMapa()).containsOnlyKeys("codigoEquipo"));
    }

    @Test
    @DisplayName("CB15 CreadorIncidencia: tipo de otra categoría → IllegalArgumentException")
    void cb15() {
        assertThatThrownBy(() -> new CreadorIncidenciaInfraestructura()
                .construir(datos("PAT-1", "SIGA"), ERROR_SISTEMA, LOGISTICA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("CR1–CR3 Chain of Responsibility: N1 → N2; N2 → Supervisor OTI; Supervisor OTI → terminal")
    void cr1aCr3() {
        ManejadorNivel cadena = cadenaCompleta();

        ResultadoDerivacion desdeN1 = cadena.derivar(NivelSoporte.N1);
        ResultadoDerivacion desdeN2 = cadena.derivar(NivelSoporte.N2);
        ResultadoDerivacion desdeSupervisor = cadena.derivar(NivelSoporte.SUPERVISOR_OTI);

        assertThat(desdeN1.esTerminal()).isFalse();
        assertThat(desdeN1.nivelDestino()).contains(NivelSoporte.N2);
        assertThat(desdeN1.bandejaDestino()).isEqualTo("N2");
        assertThat(desdeN2.esTerminal()).isFalse();
        assertThat(desdeN2.nivelDestino()).contains(NivelSoporte.SUPERVISOR_OTI);
        assertThat(desdeSupervisor.esTerminal()).isTrue();
        assertThat(desdeSupervisor.nivelDestino()).isEmpty();
    }

    @Test
    @DisplayName("CB13 ManejadorNivel sin sucesor: cadena incompleta → excepción")
    void cb13() {
        ManejadorNivel incompleta = new ManejadorN1();
        incompleta.enlazar(new ManejadorN2());

        assertThatThrownBy(() -> incompleta.derivar(NivelSoporte.SUPERVISOR_OTI))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("incompleta");
    }
}
