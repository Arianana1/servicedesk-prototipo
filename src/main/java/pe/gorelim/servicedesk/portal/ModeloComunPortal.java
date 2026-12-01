package pe.gorelim.servicedesk.portal;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import pe.gorelim.servicedesk.application.puertos.IReloj;

import java.util.List;

/**
 * Datos comunes de la barra superior del portal: usuario y rol activos, hora institucional
 * (del reloj de la aplicación; en el perfil demo, el reloj desplazable) y si el perfil demo está activo.
 */
@ControllerAdvice(assignableTypes = {RegistroIncidenciaController.class, MonitorSlaController.class})
public class ModeloComunPortal {

    /** Usuarios de prueba del cambio rápido (uno por rol). */
    public record UsuarioPrueba(String usuario, String rol) {
    }

    private static final List<UsuarioPrueba> USUARIOS_PRUEBA = List.of(
            new UsuarioPrueba("ufinal", "USUARIO_FINAL"),
            new UsuarioPrueba("tecn1", "TECNICO_N1"),
            new UsuarioPrueba("tecn2", "TECNICO_N2"),
            new UsuarioPrueba("sup", "SUPERVISOR_OTI"));

    private final IReloj reloj;
    private final Environment entorno;

    public ModeloComunPortal(IReloj reloj, Environment entorno) {
        this.reloj = reloj;
        this.entorno = entorno;
    }

    @ModelAttribute
    public void agregarDatosComunes(Model model) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        boolean autenticado = autenticacion != null && autenticacion.isAuthenticated()
                && !(autenticacion instanceof AnonymousAuthenticationToken);
        String rol = autenticado ? autenticacion.getAuthorities().stream()
                .map(autoridad -> autoridad.getAuthority().replaceFirst("^ROLE_", ""))
                .findFirst().orElse("") : "";
        model.addAttribute("usuarioActual", autenticado ? autenticacion.getName() : null);
        model.addAttribute("rolActual", rol);
        model.addAttribute("esUsuarioFinal", "USUARIO_FINAL".equals(rol));
        model.addAttribute("modoDemo", entorno.acceptsProfiles(Profiles.of("demo")));
        model.addAttribute("ahoraEpochMs", reloj.ahora().toEpochMilli());
        model.addAttribute("usuariosPrueba", USUARIOS_PRUEBA);
    }
}
