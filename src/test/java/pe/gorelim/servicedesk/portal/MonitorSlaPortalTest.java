package pe.gorelim.servicedesk.portal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import pe.gorelim.servicedesk.application.ComandoRegistro;
import pe.gorelim.servicedesk.application.EscalarSlaUC;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.monitor.SemaforoSla;
import pe.gorelim.servicedesk.application.monitor.VistaIncidenciaSla;
import pe.gorelim.servicedesk.soporte.PruebaIntegracion;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Pruebas complementarias de la interfaz (no forman parte de CN/CB del informe): Monitor SLA de solo lectura
 * y redirección por rol. UI01–UI04.
 */
class MonitorSlaPortalTest extends PruebaIntegracion {

    @Autowired
    private EscalarSlaUC escalar;

    @SuppressWarnings("unchecked")
    private List<VistaIncidenciaSla> monitorComo(String usuario, String rol, String vista) throws Exception {
        return (List<VistaIncidenciaSla>) mvc.perform(get("/monitor").param("vista", vista).with(user(usuario).roles(rol)))
                .andExpect(status().isOk())
                .andExpect(view().name("monitor-sla"))
                .andReturn().getModelAndView().getModel().get("incidencias");
    }

    private static List<String> codigos(List<VistaIncidenciaSla> vistas) {
        return vistas.stream().map(VistaIncidenciaSla::codigo).toList();
    }

    @Test
    @DisplayName("UI01 Monitor del Usuario Final: solo muestra sus propias incidencias")
    void ui01() throws Exception {
        String propia = registrarCritica().codigo();
        String ajena = registrarIncidencia.ejecutar(new ComandoRegistro(idTipo("Caída de red"), idArea("Logística"),
                "BAJA", "Impresora sin red en Logística", "PAT-9", null, null, "otro.usuario")).codigo();

        assertThat(codigos(monitorComo("ufinal", "USUARIO_FINAL", "mi-nivel"))).containsExactly(propia).doesNotContain(ajena);
    }

    @Test
    @DisplayName("UI02 Bandejas por nivel: tras el escalamiento (CU10) el ticket pasa del monitor N1 al N2; el Supervisor ve todo")
    void ui02() throws Exception {
        String codigo = registrarCritica().codigo();
        assertThat(codigos(monitorComo("tecn1", "TECNICO_N1", "mi-nivel"))).containsExactly(codigo);
        assertThat(codigos(monitorComo("tecn2", "TECNICO_N2", "mi-nivel"))).isEmpty();

        escalar.evaluar(cicloActivo(codigo), lunes(10, 0).atZone(FormatoFecha.ZONA_LIMA).toInstant());

        assertThat(codigos(monitorComo("tecn1", "TECNICO_N1", "mi-nivel"))).isEmpty();
        assertThat(codigos(monitorComo("tecn1", "TECNICO_N1", "todas"))).containsExactly(codigo);
        List<VistaIncidenciaSla> n2 = monitorComo("tecn2", "TECNICO_N2", "mi-nivel");
        assertThat(codigos(n2)).containsExactly(codigo);
        assertThat(n2.getFirst().numeroCiclo()).isEqualTo(2);
        assertThat(n2.getFirst().venceLima()).isEqualTo("23/11/2026 12:00");
        assertThat(codigos(monitorComo("sup", "SUPERVISOR_OTI", "mi-nivel"))).containsExactly(codigo);
    }

    @Test
    @DisplayName("UI03 Semáforo y trazabilidad: al 80 % el ticket aparece En alerta con el evento ALERTA_80 (CU09) y sus avisos")
    void ui03() throws Exception {
        String codigo = registrarCritica().codigo();
        reloj.fijarLima(LocalDateTime.of(2026, 11, 23, 9, 36));
        ejecutarJob().andExpect(status().isOk());

        VistaIncidenciaSla vista = monitorComo("sup", "SUPERVISOR_OTI", "mi-nivel").getFirst();

        assertThat(vista.codigo()).isEqualTo(codigo);
        assertThat(vista.semaforo()).isEqualTo(SemaforoSla.EN_ALERTA);
        assertThat(vista.consumo()).isEqualTo(80.0);
        assertThat(vista.eventos()).extracting(e -> e.tipoEvento().name()).containsExactly("CREACION", "ALERTA_80");
        assertThat(vista.avisos()).extracting(a -> a.destinatario())
                .containsExactly("N1-INFRAESTRUCTURA", "N1-INFRAESTRUCTURA", "SUPERVISOR-OTI");
    }

    @Test
    @DisplayName("UI04 Inicio de sesión por rol: Usuario Final → registro (CU01); técnicos → Monitor SLA; sin sesión → login")
    void ui04() throws Exception {
        mvc.perform(get("/monitor")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mvc.perform(formLogin("/login").user("ufinal").password("ufinal123"))
                .andExpect(redirectedUrl("/incidencias/nueva"));
        mvc.perform(formLogin("/login").user("tecn1").password("tecn1123"))
                .andExpect(redirectedUrl("/monitor"));
    }
}
