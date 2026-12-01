package pe.gorelim.servicedesk.infrastructure.persistencia;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.gorelim.servicedesk.application.FormatoFecha;
import pe.gorelim.servicedesk.application.puertos.IGeneradorCodigo;
import pe.gorelim.servicedesk.domain.modelo.ContadorTicket;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Código INC-AAAAMM-NNNN con correlativo mensual (mes calendario de Lima). Participa en la
 * transacción del registro: si el registro se revierte, el correlativo también.
 */
@Component
public class GeneradorCodigoTicket implements IGeneradorCodigo {

    private static final DateTimeFormatter PERIODO =
            DateTimeFormatter.ofPattern("yyyyMM").withZone(FormatoFecha.ZONA_LIMA);

    private final ContadorTicketJpaRepository contadores;

    public GeneradorCodigoTicket(ContadorTicketJpaRepository contadores) {
        this.contadores = contadores;
    }

    @Override
    @Transactional
    public String siguienteCodigo(Instant instante) {
        String periodo = PERIODO.format(instante);
        ContadorTicket contador = contadores.bloquearPeriodo(periodo)
                .orElseGet(() -> contadores.save(new ContadorTicket(periodo)));
        return "INC-%s-%04d".formatted(periodo, contador.siguiente());
    }
}
