package com.buendia.event_driven_development.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Objeto de domínio que representa um evento de log enriquecido.
 *
 * Diferente do LogRequest (DTO de entrada), o LogEvent carrega
 * metadados gerados internamente pela aplicação:
 * - eventId: identificador único para rastreamento
 * - timestamp: momento exato da criação do evento
 *
 * É este objeto — e não o LogRequest — que é serializado e
 * publicado na fila SQS.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogEvent {

    private String eventId;
    private LocalDateTime timestamp;
    private String userId;
    private String action;
}
