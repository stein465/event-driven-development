package com.buendia.event_driven_development.config;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

/**
 * Configuração do AWS SQS Client.
 * 
 * Esta classe configura o cliente SQS usando DefaultCredentialsProvider,
 * que busca credenciais nas seguintes fontes (em ordem):
 * 1. Variáveis de ambiente (AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY)
 * 2. Arquivo ~/.aws/credentials
 * 3. IAM role (se executado em EC2 ou container com IAM role)
 * 4. Serviços AWS (ECS, Lambda, etc.)
 * 
 * O Bean é configurado como singleton do Spring, sendo reutilizado
 * em toda a aplicação.
 */
@Slf4j
@Configuration
public class SqsConfig {
    
    // Região AWS onde a fila está localizada (ex: us-east-1, us-west-2)
    @Value("${aws.region:us-east-1}")
    private String awsRegion;
    
    // URL da fila SQS (será usada no LogService)
    @Value("${aws.sqs.queue-url}")
    private String queueUrl;
    
    /**
     * Cria um Bean de SqsClient singleton.
     * Usa DefaultCredentialsProvider para autenticação automática.
     * 
     * @return SqsClient configurado e pronto para uso
     */
    @Bean
    public SqsClient sqsClient() {
        log.info("Inicializando SQS Client para região: {}", awsRegion);
        
        return SqsClient.builder()
                // Define as credenciais usando o provedor padrão
                .credentialsProvider(DefaultCredentialsProvider.create())
                // Define a região AWS
                .region(Region.of(awsRegion))
                // Constrói o cliente
                .build();
    }
}

