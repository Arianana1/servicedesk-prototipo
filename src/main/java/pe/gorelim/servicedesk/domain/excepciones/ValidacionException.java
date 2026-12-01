package pe.gorelim.servicedesk.domain.excepciones;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Datos inválidos (FE1/FE2): transporta todos los errores detectados a la vez. */
public class ValidacionException extends RuntimeException {

    private final List<ErrorCampo> errores;

    public ValidacionException(List<ErrorCampo> errores) {
        super("Datos inválidos: " + errores);
        this.errores = List.copyOf(errores);
    }

    public static ValidacionException deCampo(String campo, String mensaje) {
        return new ValidacionException(List.of(new ErrorCampo(campo, mensaje)));
    }

    public List<ErrorCampo> getErrores() {
        return errores;
    }

    /** Errores indexados por campo (útil para las vistas). */
    public Map<String, String> comoMapa() {
        Map<String, String> mapa = new LinkedHashMap<>();
        errores.forEach(e -> mapa.putIfAbsent(e.campo(), e.mensaje()));
        return mapa;
    }
}
