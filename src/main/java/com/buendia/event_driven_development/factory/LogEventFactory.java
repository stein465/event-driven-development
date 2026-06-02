package com.buendia.event_driven_development.factory;

import com.buendia.event_driven_development.domain.LogEvent;
import com.buendia.event_driven_development.dto.LogRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PADRÃO FACTORY:
 *
 * Responsável por criar objetos LogEvent de forma centralizada e consistente.
 *
 * Por que Factory e não Builder?
 * - LogEvent sempre é criado com todos os campos preenchidos — não há estado parcial
 * - Há apenas uma forma de construir o objeto (LogRequest → LogEvent)
 * - A transformação é simples e direta; Builder seria complexidade desnecessária
 *
 * Builder seria mais adequado se LogEvent tivesse muitos campos opcionais
 * ou múltiplas formas de construção.
 */
@Slf4j
@Component
public class LogEventFactory {

    /**
     * Cria um LogEvent enriquecido a partir de um LogRequest.
     *
     * Responsabilidades da Factory:
     * - Gerar eventId único (UUID)
     * - Registrar o timestamp de criação
     * - Copiar userId e action do comando de entrada
     *
     * @param logRequest Comando com os dados do usuário
     * @return LogEvent completo e pronto para publicação
     */
    public LogEvent createLogEvent(LogRequest logRequest) {
        String eventId = UUID.randomUUID().toString();
        LocalDateTime timestamp = LocalDateTime.now();

        LogEvent logEvent = new LogEvent(eventId, timestamp, logRequest.getUserId(), logRequest.getAction());

        log.debug("LogEvent criado. EventId: {}, UserId: {}, Action: {}",
                eventId, logRequest.getUserId(), logRequest.getAction());

        return logEvent;
    }
}
