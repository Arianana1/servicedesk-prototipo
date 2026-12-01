package pe.gorelim.servicedesk.domain.excepciones;

/** Error de validación asociado a un campo de entrada. */
public record ErrorCampo(String campo, String mensaje) {
}
