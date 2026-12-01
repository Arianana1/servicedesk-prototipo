package pe.gorelim.servicedesk.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.gorelim.servicedesk.application.RegistrarIncidenciaUC;
import pe.gorelim.servicedesk.application.RegistroResultado;
import pe.gorelim.servicedesk.entrada.EntradaRegistro;

/** ITicketsREST: POST /api/tickets (multipart) → 201 / 401 / 403 / 422 / 503 (Tabla B1). */
@RestController
@RequestMapping("/api/tickets")
public class TicketsRestController {

    private final RegistrarIncidenciaUC registrarIncidencia;

    public TicketsRestController(RegistrarIncidenciaUC registrarIncidencia) {
        this.registrarIncidencia = registrarIncidencia;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RegistroResultado> registrar(
            @RequestParam(required = false) String tipoId,
            @RequestParam(required = false) String areaId,
            @RequestParam(required = false) String urgencia,
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) String codigoEquipo,
            @RequestParam(required = false) String sistemaAfectado,
            @RequestParam(required = false) MultipartFile adjunto,
            Authentication autenticacion) {
        RegistroResultado resultado = registrarIncidencia.ejecutar(EntradaRegistro.comando(tipoId, areaId, urgencia,
                descripcion, codigoEquipo, sistemaAfectado, adjunto, autenticacion.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }
}
