package pe.gorelim.servicedesk.soporte;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import pe.gorelim.servicedesk.application.ComandoRegistro;
import pe.gorelim.servicedesk.application.RegistrarIncidenciaUC;
import pe.gorelim.servicedesk.application.RegistroResultado;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Base de las pruebas de integración: contexto completo de Spring Boot, H2 en memoria, reloj
 * controlado y base limpia antes de cada caso (el catálogo semilla se conserva).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(ConfiguracionPruebas.class)
public abstract class PruebaIntegracion {

    public static final String TOKEN = "token-interno-demo";
    /** Lunes hábil de referencia (el martes 24/11/2026 no es feriado). */
    public static final LocalDateTime LUNES_0800 = LocalDateTime.of(2026, 11, 23, 8, 0);

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected JdbcTemplate jdbc;
    @Autowired
    protected RelojPrueba reloj;
    @Autowired
    protected IncidenciaRepositorioConFallo incidenciasConFallo;
    @Autowired
    protected NotificacionRepositorioConFallo notificacionesConFallo;
    @Autowired
    protected RegistrarIncidenciaUC registrarIncidencia;

    @BeforeEach
    void prepararEscenario() {
        incidenciasConFallo.fallar(false);
        notificacionesConFallo.fallar(false);
        reloj.fijarLima(LUNES_0800);
        jdbc.update("DELETE FROM notificacion");
        jdbc.update("DELETE FROM registro_historial");
        jdbc.update("DELETE FROM ciclo_sla");
        jdbc.update("DELETE FROM incidencia");
        jdbc.update("DELETE FROM adjunto");
        jdbc.update("DELETE FROM contador_ticket");
        jdbc.update("UPDATE politica_sla SET umbral_alerta = 80.0");
    }

    // ---- Catálogo semilla ----

    protected String idTipo(String nombre) {
        return String.valueOf(jdbc.queryForObject("SELECT id FROM tipo_incidencia WHERE nombre = ?", Long.class, nombre));
    }

    protected String idArea(String nombre) {
        return String.valueOf(jdbc.queryForObject("SELECT id FROM area_institucional WHERE nombre = ?", Long.class, nombre));
    }

    // ---- API ----

    /** Petición multipart válida de «Caída de red» (Infraestructura) con urgencia Alta. */
    protected MockMultipartHttpServletRequestBuilder ticketCaidaDeRed() {
        return ticketCaidaDeRedCon(Map.of());
    }

    /**
     * La misma petición, reemplazando campos (un valor vacío envía el campo vacío). Se reemplaza
     * en lugar de usar {@code param()} dos veces, que enviaría dos valores para el mismo campo.
     */
    protected MockMultipartHttpServletRequestBuilder ticketCaidaDeRedCon(Map<String, String> reemplazos) {
        Map<String, String> campos = new LinkedHashMap<>();
        campos.put("tipoId", idTipo("Caída de red"));
        campos.put("areaId", idArea("Logística"));
        campos.put("urgencia", "ALTA");
        campos.put("descripcion", "Sin conexión a la red en el piso 3");
        campos.put("codigoEquipo", "PAT-00123");
        campos.putAll(reemplazos);
        MockMultipartHttpServletRequestBuilder peticion = multipart("/api/tickets");
        campos.forEach(peticion::param);
        return peticion;
    }

    protected ResultActions enviarComo(MockMultipartHttpServletRequestBuilder peticion, String usuario, String clave)
            throws Exception {
        return mvc.perform(peticion.with(httpBasic(usuario, clave)));
    }

    protected ResultActions enviarComoUsuarioFinal(MockMultipartHttpServletRequestBuilder peticion) throws Exception {
        return enviarComo(peticion, "ufinal", "ufinal123");
    }

    protected static MockMultipartFile adjunto(String nombre, String tipo, byte[] contenido) {
        return new MockMultipartFile("adjunto", nombre, tipo, contenido);
    }

    protected ResultActions ejecutarJob() throws Exception {
        return mvc.perform(post("/internal/jobs/evaluar-sla").header("X-Internal-Token", TOKEN));
    }

    // ---- Casos de uso y consultas ----

    /** Registra (con el reloj actual) una incidencia Crítica: «Caída de red» con urgencia Alta. */
    protected RegistroResultado registrarCritica() {
        return registrarIncidencia.ejecutar(new ComandoRegistro(idTipo("Caída de red"), idArea("Administración"),
                "ALTA", "Sin conexión a la red en el piso 3", "PAT-00123", null, null, "ufinal"));
    }

    protected Long idIncidencia(String codigo) {
        return jdbc.queryForObject("SELECT id FROM incidencia WHERE codigo = ?", Long.class, codigo);
    }

    protected Long cicloActivo(String codigo) {
        return jdbc.queryForObject("SELECT c.id FROM ciclo_sla c JOIN incidencia i ON i.id = c.incidencia_id "
                + "WHERE i.codigo = ? AND c.estado = 'ACTIVO'", Long.class, codigo);
    }

    protected Map<String, Object> incidencia(String codigo) {
        return jdbc.queryForMap("SELECT * FROM incidencia WHERE codigo = ?", codigo);
    }

    protected String estadoCiclo(Long cicloId) {
        return jdbc.queryForObject("SELECT estado FROM ciclo_sla WHERE id = ?", String.class, cicloId);
    }

    protected int contar(String tabla) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + tabla, Integer.class);
    }

    protected int contarCiclos(String codigo) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ciclo_sla c JOIN incidencia i ON i.id = c.incidencia_id "
                + "WHERE i.codigo = ?", Integer.class, codigo);
    }

    protected List<String> eventosHistorial(String codigo) {
        return jdbc.queryForList("SELECT tipo_evento FROM registro_historial WHERE incidencia_id = ? ORDER BY id",
                String.class, idIncidencia(codigo));
    }

    protected List<String> destinatariosAvisos(String codigo, String textoAsunto) {
        return jdbc.queryForList("SELECT destinatario FROM notificacion WHERE incidencia_id = ? AND asunto LIKE ? "
                + "ORDER BY id", String.class, idIncidencia(codigo), "%" + textoAsunto + "%");
    }

    protected void cambiarEstadoIncidencia(String codigo, String estado) {
        jdbc.update("UPDATE incidencia SET estado = ? WHERE codigo = ?", estado, codigo);
    }

    protected static LocalDateTime lunes(int hora, int minuto) {
        return LUNES_0800.withHour(hora).withMinute(minuto);
    }
}
