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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import pe.gorelim.servicedesk.application.ComandoRegistro;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.RegistrarIncidenciaUC;
import pe.gorelim.servicedesk.application.RegistroResultado;
import pe.gorelim.servicedesk.application.puertos.ICatalogoRepositorio;
import pe.gorelim.servicedesk.domain.excepciones.ValidacionException;
import pe.gorelim.servicedesk.domain.modelo.Urgencia;
import pe.gorelim.servicedesk.entrada.EntradaRegistro;

import java.security.Principal;
import java.util.Map;

/** Portal MVC de CU01 (Figura 12): formulario, respuesta ante datos inválidos o fallo (FE1–FE3) y confirmación. */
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

    /** Página de inicio según el rol: el Usuario Final registra (CU01); los demás observan el Monitor SLA. */
    @GetMapping("/")
    public String inicio(Authentication autenticacion) {
        boolean usuarioFinal = autenticacion.getAuthorities().stream()
                .anyMatch(autoridad -> "ROLE_USUARIO_FINAL".equals(autoridad.getAuthority()));
        return usuarioFinal ? "redirect:/incidencias/nueva" : "redirect:/monitor";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/incidencias/nueva")
    public String formulario(Model model) {
        model.addAttribute("formulario", new FormularioIncidencia());
        return mostrarFormulario(model, Map.of());
    }

    @PostMapping("/incidencias")
    public String registrar(@ModelAttribute("formulario") FormularioIncidencia formulario,
                            @RequestParam(name = "adjunto", required = false) MultipartFile adjunto,
                            Principal usuario, Model model) {
        try {
            RegistroResultado resultado = registrarIncidencia.ejecutar(new ComandoRegistro(formulario.getTipoId(),
                    formulario.getAreaId(), formulario.getUrgencia(), formulario.getDescripcion(),
                    formulario.getCodigoEquipo(), formulario.getSistemaAfectado(), EntradaRegistro.archivo(adjunto),
                    usuario.getName()));
            model.addAttribute("resultado", resultado);
            model.addAttribute("inicioLima", FormatoFecha.lima(resultado.inicioCiclo()));
            model.addAttribute("venceLima", FormatoFecha.lima(resultado.venceEn()));
            return "confirmacion";
        } catch (ValidacionException e) {
            return mostrarFormulario(model, e.comoMapa());
        } catch (DataAccessException | TransactionException e) {
            log.error("Fallo de persistencia en el portal: {}", e.getMessage());
            return mostrarFormulario(model, Map.of("general", MENSAJE_REINTENTO));
        }
    }

    private String mostrarFormulario(Model model, Map<String, String> errores) {
        model.addAttribute("errores", errores);
        model.addAttribute("tipos", catalogo.tipos());
        model.addAttribute("areas", catalogo.areas());
        model.addAttribute("urgencias", Urgencia.values());
        return "registrar";
    }
}
