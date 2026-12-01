package pe.gorelim.servicedesk.infrastructure.persistencia;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.gorelim.servicedesk.domain.modelo.ContadorTicket;

import java.util.Optional;

/** Correlativos mensuales del código de ticket. */
public interface ContadorTicketJpaRepository extends JpaRepository<ContadorTicket, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ContadorTicket c where c.periodo = :periodo")
    Optional<ContadorTicket> bloquearPeriodo(@Param("periodo") String periodo);
}
