package com.buendia.event_driven_development.facade;

import com.buendia.event_driven_development.domain.LogEvent;
import com.buendia.event_driven_development.dto.LogRequest;
import com.buendia.event_driven_development.dto.LogResponse;
import com.buendia.event_driven_development.factory.LogEventFactory;
import com.buendia.event_driven_development.service.LogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * PADRÃO FACADE:
 *
 * Centraliza e orquestra todo o fluxo de processamento de um log:
 *   1. Valida o comando recebido (LogRequest)
 *   2. Cria o evento de domínio via LogEventFactory
 *   3. Publica o evento no SQS via LogService
 *   4. Retorna a resposta formatada ao Controller
 *
 * Benefícios:
 * - O Controller não conhece os detalhes internos do processamento
 * - Ponto único de orquestração — fácil de manter e evoluir
 * - Responsabilidades claramente separadas entre as camadas
 */
@Slf4j
@Component
public class LogFacade {

    private final LogEventFactory logEventFactory;
    private final LogService logService;

    public LogFacade(LogEventFactory logEventFactory, LogService logService) {
        this.logEventFactory = logEventFactory;
        this.logService = logService;
    }

    /**
     * Processa um comando de log do início ao fim.
     *
     * @param logRequest Comando com userId e action (Command Pattern)
     * @return LogResponse com messageId e status do envio
     */
    public LogResponse processLog(LogRequest logRequest) {
        validate(logRequest);

        LogEvent logEvent = logEventFactory.createLogEvent(logRequest);

        log.info("Processando log. EventId: {}, UserId: {}, Action: {}",
                logEvent.getEventId(), logEvent.getUserId(), logEvent.getAction());

        String messageId = logService.publishLog(logEvent);

        log.info("Log processado com sucesso. MessageId: {}", messageId);

        return new LogResponse(
                messageId,
                "ACCEPTED",
                LocalDateTime.now(),
                "Evento de log publicado com sucesso na fila para processamento assíncrono"
        );
    }

    private void validate(LogRequest logRequest) {
        if (logRequest == null) {
            throw new IllegalArgumentException("LogRequest não pode ser nulo");
        }
        if (logRequest.getUserId() == null || logRequest.getUserId().isBlank()) {
            throw new IllegalArgumentException("userId não pode ser vazio");
        }
        if (logRequest.getAction() == null || logRequest.getAction().isBlank()) {
            throw new IllegalArgumentException("action não pode ser vazio");
        }
    }
}
