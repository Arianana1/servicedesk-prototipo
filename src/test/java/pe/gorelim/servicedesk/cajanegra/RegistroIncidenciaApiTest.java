package pe.gorelim.servicedesk.cajanegra;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import pe.gorelim.servicedesk.soporte.Archivos;
import pe.gorelim.servicedesk.soporte.PruebaIntegracion;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** CU01 por la API REST POST /api/tickets (Tabla B1): CN26–CN38 y CN49. */
class RegistroIncidenciaApiTest extends PruebaIntegracion {

    @Test
    @DisplayName("CN26 API: Caída de red, urgencia Alta → 201; CRÍTICA; N1-INFRAESTRUCTURA; vence 11:00; historial y aviso")
    void cn26() throws Exception {
        reloj.fijarLima(lunes(9, 0));

        enviarComoUsuarioFinal(ticketCaidaDeRed())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("INC-202611-0001"))
                .andExpect(jsonPath("$.categoria").value("INFRAESTRUCTURA"))
                .andExpect(jsonPath("$.prioridad").value("CRITICA"))
                .andExpect(jsonPath("$.estado").value("ABIERTA"))
                .andExpect(jsonPath("$.nivel").value("N1"))
                .andExpect(jsonPath("$.bandeja").value("N1-INFRAESTRUCTURA"))
                .andExpect(jsonPath("$.venceEn").value("2026-11-23T16:00:00Z"));

        assertThat(eventosHistorial("INC-202611-0001")).containsExactly("CREACION");
        assertThat(destinatariosAvisos("INC-202611-0001", "CREACION")).containsExactly("N1-INFRAESTRUCTURA");
        assertThat(jdbc.queryForObject("SELECT estado FROM notificacion", String.class)).isEqualTo("PENDIENTE");
    }

    @Test
    @DisplayName("CN27 API: Error en sistema, urgencia Alta → 201; ALTA; N1-APLICACIONES")
    void cn27() throws Exception {
        var peticion = multipart("/api/tickets");
        peticion.param("tipoId", String.valueOf(idTipo("Error en sistema institucional")))
                .param("areaId", String.valueOf(idArea("Recursos Humanos")))
                .param("urgencia", "ALTA")
                .param("descripcion", "El sistema de planillas muestra un error al guardar")
                .param("sistemaAfectado", "Sistema de Planillas");

        enviarComoUsuarioFinal(peticion)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoria").value("APLICACIONES"))
                .andExpect(jsonPath("$.prioridad").value("ALTA"))
                .andExpect(jsonPath("$.bandeja").value("N1-APLICACIONES"));
    }

    @Test
    @DisplayName("CN28 Descripción de 9 caracteres → 422 (descripcion)")
    void cn28() throws Exception {
        enviarComoUsuarioFinal(ticketCaidaDeRedCon(Map.of("descripcion", "a".repeat(9))))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errores", hasSize(1)))
                .andExpect(jsonPath("$.errores[0].campo").value("descripcion"));
    }

    @Test
    @DisplayName("CN29 Descripción de 10 caracteres → 201")
    void cn29() throws Exception {
        enviarComoUsuarioFinal(ticketCaidaDeRedCon(Map.of("descripcion", "a".repeat(10))))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("CN30 Descripción de 1000 caracteres → 201")
    void cn30() throws Exception {
        enviarComoUsuarioFinal(ticketCaidaDeRedCon(Map.of("descripcion", "a".repeat(1000))))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("CN31 Descripción de 1001 caracteres → 422")
    void cn31() throws Exception {
        enviarComoUsuarioFinal(ticketCaidaDeRedCon(Map.of("descripcion", "a".repeat(1001))))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errores[0].campo").value("descripcion"));
    }

    @Test
    @DisplayName("CN32 Tipo inexistente → 422 (tipoId)")
    void cn32() throws Exception {
        enviarComoUsuarioFinal(ticketCaidaDeRedCon(Map.of("tipoId", "999")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errores", hasSize(1)))
                .andExpect(jsonPath("$.errores[0].campo").value("tipoId"));
    }

    @Test
    @DisplayName("CN33 Urgencia «URGENTE» y área ausente → 422 con ambos errores (FE1)")
    void cn33() throws Exception {
        var peticion = multipart("/api/tickets");
        peticion.param("tipoId", String.valueOf(idTipo("Caída de red")))
                .param("urgencia", "URGENTE")
                .param("descripcion", "Sin conexión a la red en el piso 3")
                .param("codigoEquipo", "PAT-00123");

        enviarComoUsuarioFinal(peticion)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errores[*].campo", containsInAnyOrder("areaId", "urgencia")));
    }

    @Test
    @DisplayName("CN34 Infraestructura sin código de equipo → 422 (codigoEquipo)")
    void cn34() throws Exception {
        enviarComoUsuarioFinal(ticketCaidaDeRedCon(Map.of("codigoEquipo", "")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errores", hasSize(1)))
                .andExpect(jsonPath("$.errores[0].campo").value("codigoEquipo"));
    }

    @Test
    @DisplayName("CN35 Sin autenticación → 401")
    void cn35() throws Exception {
        mvc.perform(ticketCaidaDeRed()).andExpect(status().isUnauthorized());
        assertThat(contar("incidencia")).isZero();
    }

    @Test
    @DisplayName("CN36 Rol TECNICO_N1 → 403")
    void cn36() throws Exception {
        enviarComo(ticketCaidaDeRed(), "tecn1", "tecn1123").andExpect(status().isForbidden());
        assertThat(contar("incidencia")).isZero();
    }

    @Test
    @DisplayName("CN37 Registro sábado 10:00 (API) → inicio lunes 08:00; vence 10:00")
    void cn37() throws Exception {
        reloj.fijarLima(LocalDateTime.of(2026, 11, 21, 10, 0));

        enviarComoUsuarioFinal(ticketCaidaDeRed())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inicioCiclo").value("2026-11-23T13:00:00Z"))
                .andExpect(jsonPath("$.venceEn").value("2026-11-23T15:00:00Z"));
    }

    @Test
    @DisplayName("CN38 Adjunto PDF real → 201")
    void cn38() throws Exception {
        var peticion = ticketCaidaDeRed();
        peticion.file(adjunto("evidencia.pdf", MediaType.APPLICATION_PDF_VALUE, Archivos.pdfReal()));

        enviarComoUsuarioFinal(peticion).andExpect(status().isCreated());
        assertThat(jdbc.queryForObject("SELECT tipo_contenido FROM adjunto", String.class)).isEqualTo("application/pdf");
    }

    @Test
    @DisplayName("CN49 Adjunto .pdf con firma no permitida → 422 (adjunto)")
    void cn49() throws Exception {
        var peticion = ticketCaidaDeRed();
        peticion.file(adjunto("evidencia.pdf", MediaType.APPLICATION_PDF_VALUE, Archivos.gif()));

        enviarComoUsuarioFinal(peticion)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errores", hasSize(1)))
                .andExpect(jsonPath("$.errores[0].campo").value("adjunto"));
        assertThat(contar("incidencia")).isZero();
    }
}
