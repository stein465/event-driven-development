package com.buendia.event_driven_development.service;

import com.buendia.event_driven_development.domain.LogEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogServiceTest {

    @Mock
    private SqsClient sqsClient;

    private LogService logService;

    @BeforeEach
    void setUp() {
        logService = new LogService(sqsClient, new ObjectMapper());
        try {
            var field = LogService.class.getDeclaredField("queueUrl");
            field.setAccessible(true);
            field.set(logService, "https://sqs.us-east-1.amazonaws.com/123456789/test-queue");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void devePublicarEventoComSucesso() {
        // ARRANGE
        LogEvent logEvent = new LogEvent(UUID.randomUUID().toString(), LocalDateTime.now(), "user123", "LOGIN");

        SendMessageResponse mockResponse = SendMessageResponse.builder()
                .messageId("msg-id-12345")
                .build();

        when(sqsClient.sendMessage(any(SendMessageRequest.class))).thenReturn(mockResponse);

        // ACT
        String messageId = logService.publishLog(logEvent);

        // ASSERT
        assertNotNull(messageId);
        assertEquals("msg-id-12345", messageId);
        verify(sqsClient, times(1)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void deveLancarExcecaoQuandoSqsFalhar() {
        // ARRANGE
        LogEvent logEvent = new LogEvent(UUID.randomUUID().toString(), LocalDateTime.now(), "user456", "PURCHASE");

        when(sqsClient.sendMessage(any(SendMessageRequest.class)))
                .thenThrow(new RuntimeException("SQS Connection Error"));

        // ACT & ASSERT
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> logService.publishLog(logEvent)
        );

        assertTrue(exception.getMessage().contains("Erro ao publicar evento de log"));
        verify(sqsClient, times(1)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void deveSerlializarLogEventCorretamenteNoPayload() {
        // ARRANGE
        String eventId = UUID.randomUUID().toString();
        LogEvent logEvent = new LogEvent(eventId, LocalDateTime.now(), "user789", "UPDATE_PROFILE");

        SendMessageResponse mockResponse = SendMessageResponse.builder()
                .messageId("msg-789")
                .build();

        when(sqsClient.sendMessage(any(SendMessageRequest.class))).thenReturn(mockResponse);

        // ACT
        logService.publishLog(logEvent);

        // ASSERT — verifica que o JSON enviado ao SQS contém os campos do LogEvent
        ArgumentCaptor<SendMessageRequest> captor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(sqsClient).sendMessage(captor.capture());

        String messageBody = captor.getValue().messageBody();
        assertTrue(messageBody.contains("user789"));
        assertTrue(messageBody.contains("UPDATE_PROFILE"));
        assertTrue(messageBody.contains("eventId"));
        assertTrue(messageBody.contains("timestamp"));
        assertTrue(messageBody.contains(eventId));
    }
}
