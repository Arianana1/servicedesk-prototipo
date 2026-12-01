package pe.gorelim.servicedesk.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.gorelim.servicedesk.domain.excepciones.ErrorCampo;
import pe.gorelim.servicedesk.domain.excepciones.ValidacionException;

import java.util.List;
import java.util.Map;

/** Traduce las excepciones de la API a los códigos del contrato: 422 {errores: [...]} y 503. */
@RestControllerAdvice(assignableTypes = {TicketsRestController.class, JobsSlaRestController.class})
public class ManejadorErroresApi {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErroresApi.class);

    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<Map<String, List<ErrorCampo>>> datosInvalidos(ValidacionException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(Map.of("errores", e.getErrores()));
    }

    /** FE3: fallo de persistencia; la transacción ya se revirtió sin datos parciales. */
    @ExceptionHandler({DataAccessException.class, TransactionException.class})
    public ResponseEntity<Map<String, List<ErrorCampo>>> falloPersistencia(RuntimeException e) {
        log.error("Fallo de persistencia en la API: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("errores", List.of(new ErrorCampo(
                "general", "No se pudo completar la operación por un fallo temporal. Intente nuevamente."))));
    }
}
