package pe.gorelim.servicedesk.application;

import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.ICatalogoRepositorio;
import pe.gorelim.servicedesk.domain.creacion.DatosRegistro;
import pe.gorelim.servicedesk.domain.excepciones.ErrorCampo;
import pe.gorelim.servicedesk.domain.excepciones.ValidacionException;
import pe.gorelim.servicedesk.domain.modelo.AreaInstitucional;
import pe.gorelim.servicedesk.domain.modelo.TipoIncidencia;
import pe.gorelim.servicedesk.domain.modelo.Urgencia;
import pe.gorelim.servicedesk.domain.politicas.ValidadorAdjunto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Validación de los campos generales de CU01 (resultado del refactoring Extract Class).
 * Revisa todos los campos y lanza una sola {@link ValidacionException} con todos los errores (FE1/FE2).
 */
@Component
public class ValidadorRegistroIncidencia {

    public static final int DESCRIPCION_MINIMA = 10;
    public static final int DESCRIPCION_MAXIMA = 1000;

    private final ICatalogoRepositorio catalogo;
    private final ValidadorAdjunto validadorAdjunto;

    public ValidadorRegistroIncidencia(ICatalogoRepositorio catalogo, ValidadorAdjunto validadorAdjunto) {
        this.catalogo = catalogo;
        this.validadorAdjunto = validadorAdjunto;
    }

    public DatosRegistro validar(ComandoRegistro cmd) {
        List<ErrorCampo> errores = new ArrayList<>();

        Optional<TipoIncidencia> tipo = identificador(cmd.tipoId()).flatMap(catalogo::buscarTipo);
        if (tipo.isEmpty()) {
            errores.add(new ErrorCampo("tipoId", "Seleccione un tipo de incidencia válido."));
        }
        Optional<AreaInstitucional> area = identificador(cmd.areaId()).flatMap(catalogo::buscarArea);
        if (area.isEmpty()) {
            errores.add(new ErrorCampo("areaId", "Seleccione un área institucional válida."));
        }
        Optional<Urgencia> urgencia = Urgencia.desde(cmd.urgencia());
        if (urgencia.isEmpty()) {
            errores.add(new ErrorCampo("urgencia", "La urgencia debe ser ALTA, MEDIA o BAJA."));
        }
        String descripcion = cmd.descripcion() == null ? "" : cmd.descripcion().strip();
        if (descripcion.length() < DESCRIPCION_MINIMA || descripcion.length() > DESCRIPCION_MAXIMA) {
            errores.add(new ErrorCampo("descripcion", "La descripción debe tener entre "
                    + DESCRIPCION_MINIMA + " y " + DESCRIPCION_MAXIMA + " caracteres."));
        }
        Optional.ofNullable(cmd.adjunto())
                .flatMap(adjunto -> validadorAdjunto.validar(adjunto.contenido()))
                .ifPresent(mensaje -> errores.add(new ErrorCampo("adjunto", mensaje)));

        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        return new DatosRegistro(tipo.get(), area.get(), urgencia.get(), descripcion,
                cmd.codigoEquipo(), cmd.sistemaAfectado(), cmd.solicitante());
    }

    private static Optional<Long> identificador(String texto) {
        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.valueOf(texto.strip()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
