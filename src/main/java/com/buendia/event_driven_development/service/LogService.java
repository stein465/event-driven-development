package com.buendia.event_driven_development.service;

import com.buendia.event_driven_development.domain.LogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;
import tools.jackson.databind.ObjectMapper;

/**
 * PADRÃO PUBLISHER-SUBSCRIBER:
 *
 * Este serviço atua como Publisher — publica eventos de domínio (LogEvent)
 * na fila SQS para que zero ou mais Subscribers os processem de forma
 * assíncrona e independente.
 *
 * O LogService não conhece quem vai consumir a mensagem nem quantos
 * consumidores existem. Essa é a essência do desacoplamento.
 */
@Slf4j
@Service
public class LogService {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.queue-url}")
    private String queueUrl;

    public LogService(SqsClient sqsClient, ObjectMapper objectMapper) {
        this.sqsClient = sqsClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Serializa o LogEvent para JSON e o publica na fila SQS.
     *
     * @param logEvent Evento de domínio enriquecido com eventId e timestamp
     * @return MessageId retornado pelo SQS
     */
    public String publishLog(LogEvent logEvent) {
        try {
            String messageBody = objectMapper.writeValueAsString(logEvent);

            log.info("Publicando evento. EventId: {}, UserId: {}, Action: {}",
                    logEvent.getEventId(), logEvent.getUserId(), logEvent.getAction());

            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(messageBody)
                    .build();

            SendMessageResponse response = sqsClient.sendMessage(request);

            log.info("Evento publicado com sucesso. MessageId: {}", response.messageId());

            return response.messageId();

        } catch (Exception e) {
            log.error("Erro ao publicar evento. EventId: {}", logEvent.getEventId(), e);
            throw new RuntimeException("Erro ao publicar evento de log: " + e.getMessage(), e);
        }
    }
}
