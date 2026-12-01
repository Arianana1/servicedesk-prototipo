package pe.gorelim.servicedesk.portal;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.gorelim.servicedesk.application.monitor.ConsultarMonitorSla;
import pe.gorelim.servicedesk.application.monitor.VistaIncidenciaSla;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Monitor SLA del prototipo (solo lectura): hace visibles el registro (CU01), la alerta del 80 %
 * (regla CU09) y el escalamiento automático (CU10). No ofrece acciones de atención, resolución,
 * comentarios ni edición, que pertenecen a casos de uso fuera del prototipo.
 * <ul>
 *   <li>Usuario Final: sus propias incidencias.</li>
 *   <li>Técnico N1 / N2: por defecto las de su nivel vigente; {@code ?vista=todas} muestra todas.</li>
 *   <li>Supervisor OTI: todas.</li>
 * </ul>
 */
@Controller
public class MonitorSlaController {

    private static final String ROL_USUARIO_FINAL = "ROLE_USUARIO_FINAL";
    private static final Map<String, NivelSoporte> NIVEL_POR_ROL = Map.of(
            "ROLE_TECNICO_N1", NivelSoporte.N1,
            "ROLE_TECNICO_N2", NivelSoporte.N2);

    private final ConsultarMonitorSla consultarMonitor;

    public MonitorSlaController(ConsultarMonitorSla consultarMonitor) {
        this.consultarMonitor = consultarMonitor;
    }

    @GetMapping("/monitor")
    public String monitor(@RequestParam(defaultValue = "mi-nivel") String vista, Authentication autenticacion,
                          Model model) {
        boolean usuarioFinal = tieneRol(autenticacion, ROL_USUARIO_FINAL);
        Optional<NivelSoporte> nivelDelRol = autenticacion.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(NIVEL_POR_ROL::get)
                .filter(nivel -> nivel != null)
                .findFirst();
        boolean verTodas = "todas".equals(vista);

        String solicitante = usuarioFinal ? autenticacion.getName() : null;
        NivelSoporte nivel = verTodas ? null : nivelDelRol.orElse(null);
        List<VistaIncidenciaSla> incidencias = consultarMonitor.listar(solicitante, nivel);

        model.addAttribute("incidencias", incidencias);
        model.addAttribute("nivelDelRol", nivelDelRol.orElse(null));
        model.addAttribute("verTodas", verTodas || nivelDelRol.isEmpty());
        model.addAttribute("puedeFiltrar", nivelDelRol.isPresent());
        return "monitor-sla";
    }

    private static boolean tieneRol(Authentication autenticacion, String rol) {
        return autenticacion.getAuthorities().stream().anyMatch(autoridad -> rol.equals(autoridad.getAuthority()));
    }
}
