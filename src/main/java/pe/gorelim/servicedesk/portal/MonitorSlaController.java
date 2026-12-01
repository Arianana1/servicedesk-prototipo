package pe.gorelim.servicedesk.portal;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.gorelim.servicedesk.application.monitor.ConsultarMonitorSla;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Monitor SLA (solo lectura): evidencia observable de la regla CU09 (alerta del 80 %) y de CU10
 * (escalamiento automático) para los receptores de sus avisos. No ofrece acciones de atención,
 * resolución, comentarios ni edición, que pertenecen a casos de uso fuera del prototipo.
 * <ul>
 *   <li>Técnico N1 / N2: por defecto, las incidencias de su nivel vigente; {@code ?vista=todas} muestra todas.</li>
 *   <li>Supervisor OTI: todas.</li>
 * </ul>
 */
@Controller
public class MonitorSlaController {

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
        Optional<NivelSoporte> nivelDelRol = autenticacion.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(NIVEL_POR_ROL::get)
                .filter(Objects::nonNull)
                .findFirst();
        boolean verTodas = "todas".equals(vista) || nivelDelRol.isEmpty();

        model.addAttribute("incidencias", consultarMonitor.listar(verTodas ? null : nivelDelRol.get()));
        model.addAttribute("nivelDelRol", nivelDelRol.orElse(null));
        model.addAttribute("verTodas", verTodas);
        model.addAttribute("puedeFiltrar", nivelDelRol.isPresent());
        return "monitor-sla";
    }
}
