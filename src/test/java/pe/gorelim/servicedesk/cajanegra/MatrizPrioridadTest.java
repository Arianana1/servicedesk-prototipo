package pe.gorelim.servicedesk.cajanegra;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.gorelim.servicedesk.domain.modelo.Criticidad;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;
import pe.gorelim.servicedesk.domain.modelo.Urgencia;
import pe.gorelim.servicedesk.domain.politicas.IPriorizador;
import pe.gorelim.servicedesk.domain.politicas.MatrizPrioridad;

import static org.assertj.core.api.Assertions.assertThat;

/** Partición de equivalencia sobre la matriz de prioridad (Tabla 3): CN01–CN09. */
class MatrizPrioridadTest {

    private final IPriorizador matriz = new MatrizPrioridad();

    @Test
    @DisplayName("CN01 Criticidad Alta × urgencia Alta → Crítica")
    void cn01() {
        assertThat(matriz.priorizar(Criticidad.ALTA, Urgencia.ALTA)).isEqualTo(Prioridad.CRITICA);
    }

    @Test
    @DisplayName("CN02 Criticidad Alta × urgencia Media → Alta")
    void cn02() {
        assertThat(matriz.priorizar(Criticidad.ALTA, Urgencia.MEDIA)).isEqualTo(Prioridad.ALTA);
    }

    @Test
    @DisplayName("CN03 Criticidad Alta × urgencia Baja → Media")
    void cn03() {
        assertThat(matriz.priorizar(Criticidad.ALTA, Urgencia.BAJA)).isEqualTo(Prioridad.MEDIA);
    }

    @Test
    @DisplayName("CN04 Criticidad Media × urgencia Alta → Alta")
    void cn04() {
        assertThat(matriz.priorizar(Criticidad.MEDIA, Urgencia.ALTA)).isEqualTo(Prioridad.ALTA);
    }

    @Test
    @DisplayName("CN05 Criticidad Media × urgencia Media → Media")
    void cn05() {
        assertThat(matriz.priorizar(Criticidad.MEDIA, Urgencia.MEDIA)).isEqualTo(Prioridad.MEDIA);
    }

    @Test
    @DisplayName("CN06 Criticidad Media × urgencia Baja → Baja")
    void cn06() {
        assertThat(matriz.priorizar(Criticidad.MEDIA, Urgencia.BAJA)).isEqualTo(Prioridad.BAJA);
    }

    @Test
    @DisplayName("CN07 Criticidad Baja × urgencia Alta → Media")
    void cn07() {
        assertThat(matriz.priorizar(Criticidad.BAJA, Urgencia.ALTA)).isEqualTo(Prioridad.MEDIA);
    }

    @Test
    @DisplayName("CN08 Criticidad Baja × urgencia Media → Baja")
    void cn08() {
        assertThat(matriz.priorizar(Criticidad.BAJA, Urgencia.MEDIA)).isEqualTo(Prioridad.BAJA);
    }

    @Test
    @DisplayName("CN09 Criticidad Baja × urgencia Baja → Baja")
    void cn09() {
        assertThat(matriz.priorizar(Criticidad.BAJA, Urgencia.BAJA)).isEqualTo(Prioridad.BAJA);
    }
}
