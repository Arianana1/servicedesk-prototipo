package pe.gorelim.servicedesk.application;

import pe.gorelim.servicedesk.domain.modelo.Categoria;
import pe.gorelim.servicedesk.domain.modelo.EstadoTicket;
import pe.gorelim.servicedesk.domain.modelo.NivelSoporte;
import pe.gorelim.servicedesk.domain.modelo.Prioridad;

import java.time.Instant;

/** Resultado de CU01 (respuesta 201 de la Tabla B1 y datos de la confirmación del portal). */
public record RegistroResultado(
        String codigo,
        String tipo,
        Categoria categoria,
        Prioridad prioridad,
        EstadoTicket estado,
        NivelSoporte nivel,
        String bandeja,
        Instant inicioCiclo,
        Instant venceEn) {
}
