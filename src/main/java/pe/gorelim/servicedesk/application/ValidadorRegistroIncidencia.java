package pe.gorelim.servicedesk.application;

import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.puertos.ICatalogoRepositorio;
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
 * Validación de los campos generales de CU01, resultado del refactoring Extract Class (Figura 21).
 * Revisa todos los campos y lanza una sola {@link ValidacionException} con todos los errores (FE1/FE2).
 */
@Component
public class ValidadorRegistroIncidencia {

    public static final int DESCRIPCION_MIN = 10;
    public static final int DESCRIPCION_MAX = 1000;

    /** Datos generales ya validados que necesita el caso de uso. */
    public record EntradaValida(TipoIncidencia tipo, AreaInstitucional area, Urgencia urgencia) {
    }

    private final ICatalogoRepositorio catalogo;

    public ValidadorRegistroIncidencia(ICatalogoRepositorio catalogo) {
        this.catalogo = catalogo;
    }

    public EntradaValida validar(ComandoRegistro cmd) {
        List<ErrorCampo> errores = new ArrayList<>();
        Optional<TipoIncidencia> tipo = buscarTipo(cmd.tipoId(), errores);
        Optional<AreaInstitucional> area = buscarArea(cmd.areaId(), errores);
        Urgencia urgencia = interpretarUrgencia(cmd.urgencia(), errores);
        validarDescripcion(cmd.descripcion(), errores);
        Optional.ofNullable(cmd.adjunto())
                .flatMap(adjunto -> ValidadorAdjunto.validar(adjunto.contenido()))
                .ifPresent(errores::add);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        return new EntradaValida(tipo.orElseThrow(), area.orElseThrow(), urgencia);
    }

    private Optional<TipoIncidencia> buscarTipo(Long tipoId, List<ErrorCampo> errores) {
        Optional<TipoIncidencia> tipo = tipoId == null ? Optional.empty() : catalogo.tipo(tipoId);
        if (tipo.isEmpty()) {
            errores.add(new ErrorCampo("tipoId", "Seleccione un tipo de incidencia válido."));
        }
        return tipo;
    }

    private Optional<AreaInstitucional> buscarArea(Long areaId, List<ErrorCampo> errores) {
        Optional<AreaInstitucional> area = areaId == null ? Optional.empty() : catalogo.area(areaId);
        if (area.isEmpty()) {
            errores.add(new ErrorCampo("areaId", "Seleccione un área institucional válida."));
        }
        return area;
    }

    private static Urgencia interpretarUrgencia(String valor, List<ErrorCampo> errores) {
        Optional<Urgencia> urgencia = Urgencia.desde(valor);
        if (urgencia.isEmpty()) {
            errores.add(new ErrorCampo("urgencia", "La urgencia debe ser ALTA, MEDIA o BAJA."));
        }
        return urgencia.orElse(null);
    }

    private static void validarDescripcion(String descripcion, List<ErrorCampo> errores) {
        int longitud = descripcion == null ? 0 : descripcion.strip().length();
        if (longitud < DESCRIPCION_MIN || longitud > DESCRIPCION_MAX) {
            errores.add(new ErrorCampo("descripcion", "La descripción debe tener entre "
                    + DESCRIPCION_MIN + " y " + DESCRIPCION_MAX + " caracteres."));
        }
    }
}
