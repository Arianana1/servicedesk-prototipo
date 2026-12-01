package pe.gorelim.servicedesk.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.gorelim.servicedesk.application.ComandoRegistro;
import pe.gorelim.servicedesk.application.RegistrarIncidenciaUC;
import pe.gorelim.servicedesk.application.RegistroResultado;
import pe.gorelim.servicedesk.entrada.EntradaRegistro;

import java.security.Principal;

/** ITicketsREST: POST /api/tickets (multipart) → 201 / 401 / 403 / 422 / 503 (Tabla B1). */
@RestController
@RequestMapping("/api/tickets")
public class TicketsRestController {

    private final RegistrarIncidenciaUC registrarIncidencia;

    public TicketsRestController(RegistrarIncidenciaUC registrarIncidencia) {
        this.registrarIncidencia = registrarIncidencia;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroResultado registrar(
            @RequestParam(required = false) Long tipoId,
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String urgencia,
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) String codigoEquipo,
            @RequestParam(required = false) String sistemaAfectado,
            @RequestParam(required = false) MultipartFile adjunto,
            Principal usuario) {
        return registrarIncidencia.ejecutar(new ComandoRegistro(tipoId, areaId, urgencia, descripcion, codigoEquipo,
                sistemaAfectado, EntradaRegistro.archivo(adjunto), usuario.getName()));
    }
}
