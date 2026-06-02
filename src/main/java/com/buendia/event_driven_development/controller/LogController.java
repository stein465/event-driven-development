package com.buendia.event_driven_development.controller;

import com.buendia.event_driven_development.dto.LogRequest;
import com.buendia.event_driven_development.dto.LogResponse;
import com.buendia.event_driven_development.facade.LogFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * Recebe requisições HTTP e delega o processamento à LogFacade.
 *
 * O Controller não contém lógica de negócio — seu único papel é:
 * traduzir a requisição HTTP em um comando (LogRequest) e devolver
 * a resposta HTTP adequada.
 */
@Slf4j
@RestController
@RequestMapping("/logs")
public class LogController {

    private final LogFacade logFacade;

    public LogController(LogFacade logFacade) {
        this.logFacade = logFacade;
    }

    /**
     * POST /logs
     *
     * Aceita um comando de log e retorna HTTP 202 Accepted,
     * indicando que o evento foi enfileirado para processamento assíncrono.
     */







    @PostMapping
    public ResponseEntity<LogResponse> publishLog(@RequestBody LogRequest logRequest) {
        try {
            log.info("Requisição recebida. UserId: {}, Action: {}",
                    logRequest.getUserId(), logRequest.getAction());

            LogResponse response = logFacade.processLog(logRequest);

            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);

        } catch (IllegalArgumentException e) {
            log.warn("Requisição inválida: {}", e.getMessage());

            LogResponse errorResponse = new LogResponse(null, "BAD_REQUEST", LocalDateTime.now(), e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);

        } catch (Exception e) {
            log.error("Erro inesperado ao processar requisição", e);

            LogResponse errorResponse = new LogResponse(null, "ERROR", LocalDateTime.now(), "Erro interno ao processar a requisição");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
