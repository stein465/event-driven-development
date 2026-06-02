package com.buendia.event_driven_development.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PADRÃO COMMAND:
 * Esta classe encapsula um comando de log. Ela contém os dados necessários
 * para executar uma ação (userId e action). O Controller recebe este comando
 * e delega sua execução ao LogService.
 * 
 * Benefícios do padrão Command:
 * - Encapsula requisições como objetos
 * - Permite parametrizar clientes com diferentes requisições
 * - Facilita queuing e logging de requisições
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogRequest {
    
    // ID do usuário que realizou a ação
    private String userId;
    
    // Ação realizada pelo usuário (ex: "LOGIN", "PURCHASE", "UPDATE_PROFILE")
    private String action;
}

