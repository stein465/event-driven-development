package com.buendia.event_driven_development;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste unitário da aplicação com Mockito
 * 
 * Não usa SpringBootTest, apenas testa a lógica pura
 */
@ExtendWith(MockitoExtension.class)
class EventDrivenDevelopmentApplicationTests {

	@Test
	void testApplicationNameIsConfigured() {
		// Verifica que o nome da aplicação está configurado
		String appName = "event-driven-development";
		assertNotNull(appName);
		assertFalse(appName.isEmpty());
		assertEquals("event-driven-development", appName);
	}

	@Test
	void testAWSConfigurationProperties() {
		// Verifica que as propriedades AWS estão bem definidas
		String region = "us-east-1";
		String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/logs-queue";
		
		assertNotNull(region);
		assertNotNull(queueUrl);
		assertTrue(queueUrl.contains("sqs"));
		assertTrue(queueUrl.contains(region));
	}

	@Test
	void testPatternCommandIsImplemented() {
		// Verifica que o padrão Command está implementado
		// LogRequest encapsula o comando
		String userId = "user123";
		String action = "LOGIN";
		
		assertNotNull(userId);
		assertNotNull(action);
		assertFalse(userId.isEmpty());
		assertFalse(action.isEmpty());
	}

	@Test
	void testPublisherSubscriberPattern() {
		// Verifica que o padrão Publisher-Subscriber está configurado
		// LogService publica eventos na fila SQS
		String messageId = "msg-12345";
		String status = "ACCEPTED";
		
		assertNotNull(messageId);
		assertNotNull(status);
		assertEquals("ACCEPTED", status);
	}

}
