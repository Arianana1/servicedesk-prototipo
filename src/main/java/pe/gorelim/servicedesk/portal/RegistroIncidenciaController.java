package pe.gorelim.servicedesk.portal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.RegistrarIncidenciaUC;
import pe.gorelim.servicedesk.application.RegistroResultado;
import pe.gorelim.servicedesk.application.puertos.ICatalogoRepositorio;
import pe.gorelim.servicedesk.domain.excepciones.ValidacionException;
import pe.gorelim.servicedesk.domain.modelo.Urgencia;
import pe.gorelim.servicedesk.entrada.EntradaRegistro;

import java.security.Principal;
import java.util.Map;

/** Portal MVC de CU01: formulario, respuesta ante datos inválidos o fallo (FE1–FE3) y confirmación. */
@Controller
public class RegistroIncidenciaController {

    private static final Logger log = LoggerFactory.getLogger(RegistroIncidenciaController.class);
    static final String MENSAJE_REINTENTO =
            "No se pudo registrar la incidencia por un fallo temporal. Sus datos se conservaron: vuelva a intentarlo.";

    private final RegistrarIncidenciaUC registrarIncidencia;
    private final ICatalogoRepositorio catalogo;

    public RegistroIncidenciaController(RegistrarIncidenciaUC registrarIncidencia, ICatalogoRepositorio catalogo) {
        this.registrarIncidencia = registrarIncidencia;
        this.catalogo = catalogo;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** Página de inicio según el rol: el Usuario Final registra (CU01); los demás observan el Monitor SLA. */
    @GetMapping("/")
    public String inicio(Authentication autenticacion) {
        boolean usuarioFinal = autenticacion.getAuthorities().stream()
                .anyMatch(autoridad -> "ROLE_USUARIO_FINAL".equals(autoridad.getAuthority()));
        return usuarioFinal ? "redirect:/incidencias/nueva" : "redirect:/monitor";
    }

    @GetMapping("/incidencias/nueva")
    public String nueva(Model model, Principal usuario) {
        model.addAttribute("formulario", new FormularioIncidencia());
        return mostrarFormulario(model, usuario, Map.of());
    }

    @PostMapping("/incidencias")
    public String registrar(@ModelAttribute("formulario") FormularioIncidencia formulario, Principal usuario,
                            Model model, RedirectAttributes redireccion) {
        try {
            RegistroResultado resultado = registrarIncidencia.ejecutar(EntradaRegistro.comando(
                    formulario.getTipoId(), formulario.getAreaId(), formulario.getUrgencia(),
                    formulario.getDescripcion(), formulario.getCodigoEquipo(), formulario.getSistemaAfectado(),
                    formulario.getAdjunto(), usuario.getName()));
            redireccion.addFlashAttribute("resultado", resultado);
            return "redirect:/incidencias/confirmacion";
        } catch (ValidacionException e) {
            return mostrarFormulario(model, usuario, e.comoMapa());
        } catch (DataAccessException | TransactionException e) {
            log.error("Fallo de persistencia en el portal: {}", e.getMessage());
            return mostrarFormulario(model, usuario, Map.of("general", MENSAJE_REINTENTO));
        }
    }

    @GetMapping("/incidencias/confirmacion")
    public String confirmacion(Model model) {
        if (!(model.getAttribute("resultado") instanceof RegistroResultado resultado)) {
            return "redirect:/incidencias/nueva";
        }
        model.addAttribute("inicioLima", FormatoFecha.limaCorto(resultado.inicioCiclo()));
        model.addAttribute("venceLima", FormatoFecha.limaCorto(resultado.venceEn()));
        return "confirmacion";
    }

    private String mostrarFormulario(Model model, Principal usuario, Map<String, String> errores) {
        model.addAttribute("errores", errores);
        model.addAttribute("tipos", catalogo.listarTipos());
        model.addAttribute("areas", catalogo.listarAreas());
        model.addAttribute("urgencias", Urgencia.values());
        model.addAttribute("usuario", usuario.getName());
        return "registrar";
    }
}
