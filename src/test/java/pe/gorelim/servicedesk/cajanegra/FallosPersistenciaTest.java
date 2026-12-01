package pe.gorelim.servicedesk.cajanegra;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.gorelim.servicedesk.soporte.PruebaIntegracion;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** FE3 de CU01 — fallo de persistencia: CN47, CN48 y CN50. */
class FallosPersistenciaTest extends PruebaIntegracion {

    @Test
    @DisplayName("CN47 Fallo de BD en la API (antes de escribir) → 503; sin avisos pendientes")
    void cn47() throws Exception {
        incidenciasConFallo.fallar(true);

        enviarComoUsuarioFinal(ticketCaidaDeRed())
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.errores[0].campo").value("general"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM notificacion WHERE estado = 'PENDIENTE'", Integer.class))
                .isZero();
    }

    @Test
    @DisplayName("CN48 Fallo de BD en el portal → formulario con mensaje de reintento y datos conservados")
    void cn48() throws Exception {
        incidenciasConFallo.fallar(true);
        String descripcion = "Sin conexión a la red en el piso 3";

        var peticion = multipart("/incidencias");
        peticion.param("tipoId", String.valueOf(idTipo("Caída de red")))
                .param("areaId", String.valueOf(idArea("Logística")))
                .param("urgencia", "ALTA")
                .param("descripcion", descripcion)
                .param("codigoEquipo", "PAT-00123");

        mvc.perform(peticion.with(user("ufinal").roles("USUARIO_FINAL")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("registrar"))
                .andExpect(model().attribute("errores", hasKey("general")))
                .andExpect(model().attribute("formulario",
                        hasProperty("descripcion", is(descripcion))));
        assertThat(contar("incidencia")).isZero();
    }

    @Test
    @DisplayName("CN50 Fallo de BD en la última escritura (aviso) → 503; sin incidencia, ciclo ni historial nuevos")
    void cn50() throws Exception {
        Map<String, Integer> antes = conteos();
        notificacionesConFallo.fallar(true);

        enviarComoUsuarioFinal(ticketCaidaDeRed()).andExpect(status().isServiceUnavailable());

        assertThat(conteos()).isEqualTo(antes);
        assertThat(contar("contador_ticket")).isZero();
    }

    private Map<String, Integer> conteos() {
        return Map.of("incidencia", contar("incidencia"), "ciclo_sla", contar("ciclo_sla"),
                "registro_historial", contar("registro_historial"));
    }
}
