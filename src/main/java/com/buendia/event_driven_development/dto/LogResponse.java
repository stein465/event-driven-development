package com.buendia.event_driven_development.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO de resposta da API REST.
 * Retorna informações sobre o processamento da requisição.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogResponse {
    
    // Identificador único da mensagem no SQS
    private String messageId;
    
    // Status do processamento
    private String status;
    
    // Timestamp de quando a mensagem foi enviada
    private LocalDateTime timestamp;
    
    // Mensagem informativa
    private String message;
}

