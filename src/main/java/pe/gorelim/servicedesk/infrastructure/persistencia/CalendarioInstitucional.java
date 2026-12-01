package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.stereotype.Component;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.domain.modelo.Feriado;
import pe.gorelim.servicedesk.domain.politicas.CalendarioHabiles;
import pe.gorelim.servicedesk.domain.politicas.ICalendarioHabiles;

import java.time.Instant;

/**
 * Calendario institucional (componente «Calendario institucional», Figura 22): delega en CalendarioHabiles
 * la regla de la sección 3.1 con los feriados configurados en la base (FeriadoJpaRepository).
 */
@Component
public class CalendarioInstitucional implements ICalendarioHabiles {

    private final FeriadoJpaRepository feriados;
    private volatile CalendarioHabiles calendario;

    public CalendarioInstitucional(FeriadoJpaRepository feriados) {
        this.feriados = feriados;
    }

    @Override
    public Instant siguienteInstanteHabil(Instant instante) {
        return calendario().siguienteInstanteHabil(instante);
    }

    @Override
    public Instant sumarMinutosHabiles(Instant inicio, long minutos) {
        return calendario().sumarMinutosHabiles(inicio, minutos);
    }

    @Override
    public long minutosHabilesEntre(Instant desde, Instant hasta) {
        return calendario().minutosHabilesEntre(desde, hasta);
    }

    private CalendarioHabiles calendario() {
        CalendarioHabiles actual = calendario;
        if (actual == null) {
            actual = new CalendarioHabiles(FormatoFecha.ZONA_LIMA,
                    feriados.findAll().stream().map(Feriado::getFecha).toList());
            calendario = actual;
        }
        return actual;
    }
}
