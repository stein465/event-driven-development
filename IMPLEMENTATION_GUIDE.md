# API REST com Padrões Command, Facade, Factory e Publisher-Subscriber

## Visão Geral

Esta API demonstra quatro padrões de design aplicados em conjunto em uma arquitetura orientada a eventos.

Um comando de log (`LogRequest`) é recebido via HTTP, transformado em um evento de domínio enriquecido (`LogEvent`) e publicado de forma assíncrona em uma fila AWS SQS.

---

## Padrões Implementados

### Command
`LogRequest` encapsula o comando recebido da API — contém apenas os dados de entrada (`userId` e `action`). O Controller não executa a ação diretamente; ele entrega o comando para a Facade.

### Facade
`LogFacade` é o único ponto de entrada para o processamento. Ela orquestra todas as etapas: valida o comando, cria o evento via Factory e delega a publicação ao Service. O Controller não conhece nenhuma dessas etapas — apenas chama a Facade.

### Factory
`LogEventFactory` é responsável por criar objetos `LogEvent` de forma centralizada e consistente. Ela enriquece o comando de entrada com `eventId` (UUID) e `timestamp`, garantindo que todo evento publicado tenha esses metadados.

> **Por que Factory e não Builder?**
> O `LogEvent` é sempre criado completo — não há campos opcionais nem múltiplas formas de construção. Factory é direta e suficiente para esse caso. Builder seria mais adequado se houvesse campos opcionais ou etapas de construção encadeadas.

### Publisher-Subscriber
`LogService` publica o `LogEvent` serializado em JSON na fila SQS. Ele não conhece quem vai consumir a mensagem. Subscribers (consumidores) independentes podem processar o mesmo evento sem se conhecerem.

---

## Arquitetura em Camadas

```
CLIENT (Postman / Frontend)
        │
        │  POST /logs  {"userId": "...", "action": "..."}
        ▼
┌─────────────────────────────┐
│  CONTROLLER  (LogController) │  Recebe HTTP, delega à Facade, retorna resposta
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│  FACADE      (LogFacade)    │  Valida → cria evento → publica → retorna resposta
└──────┬───────────────┬──────┘
       │               │
       ▼               ▼
┌─────────────┐  ┌─────────────────┐
│  FACTORY    │  │  SERVICE        │
│ (LogEvent   │  │  (LogService)   │
│  Factory)   │  │  Publisher SQS  │
└──────┬──────┘  └────────┬────────┘
       │                  │
       │  LogEvent         │  SendMessageRequest (JSON)
       └──────────────────▼
                   ┌──────────────┐
                   │   AWS SQS    │
                   └──────┬───────┘
                          │
              ┌───────────┴────────────┐
              ▼                        ▼
       Subscriber 1             Subscriber 2
       (Analytics)              (Logging DB)
```

---

## Fluxo da Requisição

```
T0  Cliente envia POST /logs
      └─ {"userId": "user123", "action": "LOGIN"}

T1  LogController recebe a requisição
      └─ Delega para logFacade.processLog(logRequest)

T2  LogFacade valida o comando
      └─ Verifica userId e action não nulos/vazios

T3  LogFacade chama LogEventFactory
      └─ Cria LogEvent com eventId (UUID) e timestamp

T4  LogFacade chama LogService
      └─ LogService serializa LogEvent → JSON
      └─ Publica na fila SQS
      └─ Retorna messageId

T5  LogFacade retorna LogResponse ao Controller

T6  LogController retorna HTTP 202 Accepted ao cliente
      └─ {"messageId": "...", "status": "ACCEPTED", ...}

T7+ Subscribers processam a mensagem de forma assíncrona
      └─ DatabaseSubscriber salva em banco
      └─ AnalyticsSubscriber envia para analytics
      └─ (Cada um processa de forma independente)
```

---

## Estrutura de Arquivos

```
src/main/java/com/buendia/event_driven_development/
├── controller/
│   └── LogController.java       # Entrada HTTP — sem lógica de negócio
├── facade/
│   └── LogFacade.java           # Orquestrador do fluxo completo
├── factory/
│   └── LogEventFactory.java     # Criação centralizada do LogEvent
├── service/
│   └── LogService.java          # Publisher — envia LogEvent ao SQS
├── domain/
│   └── LogEvent.java            # Objeto de domínio (eventId + timestamp + dados)
├── dto/
│   ├── LogRequest.java          # Command — entrada da API
│   └── LogResponse.java         # Resposta HTTP
├── config/
│   └── SqsConfig.java           # Bean do SqsClient
└── EventDrivenDevelopmentApplication.java
```

---

## Responsabilidade de Cada Camada

| Camada | Classe | Responsabilidade |
|--------|--------|-----------------|
| Controller | `LogController` | Recebe HTTP, trata erros HTTP, retorna status code |
| Facade | `LogFacade` | Valida, orquestra, retorna `LogResponse` |
| Factory | `LogEventFactory` | Cria `LogEvent` com UUID e timestamp |
| Service | `LogService` | Serializa e publica no SQS |
| Domain | `LogEvent` | Representa o evento enriquecido |
| DTO | `LogRequest` | Dado de entrada (Command Pattern) |
| DTO | `LogResponse` | Dado de saída da API |
| Config | `SqsConfig` | Configura o bean `SqsClient` |

---

## Modelos de Dados

### Entrada — LogRequest (Command)

```json
{
  "userId": "user123",
  "action": "LOGIN"
}
```

### Evento publicado no SQS — LogEvent

```json
{
  "eventId": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
  "timestamp": "2024-05-28T15:30:45.123456",
  "userId": "user123",
  "action": "LOGIN"
}
```

### Resposta HTTP 202 Accepted — LogResponse

```json
{
  "messageId": "abc123def456xyz789",
  "status": "ACCEPTED",
  "timestamp": "2024-05-28T15:30:45.123456",
  "message": "Evento de log publicado com sucesso na fila para processamento assíncrono"
}
```

### Resposta HTTP 400 Bad Request

```json
{
  "messageId": null,
  "status": "BAD_REQUEST",
  "timestamp": "2024-05-28T15:30:45.123456",
  "message": "userId não pode ser vazio"
}
```

---

## Exemplos de Payload

```json
{ "userId": "user123", "action": "LOGIN" }
{ "userId": "user456", "action": "PURCHASE" }
{ "userId": "user789", "action": "UPDATE_PROFILE" }
{ "userId": "user101", "action": "DOWNLOAD_FILE" }
{ "userId": "user202", "action": "LOGOUT" }
```

---

## Tratamento de Erros

| Situação | Onde é tratado | Resposta HTTP |
|----------|---------------|---------------|
| `userId` ou `action` vazio | `LogFacade.validate()` | 400 Bad Request |
| `LogRequest` nulo | `LogFacade.validate()` | 400 Bad Request |
| Falha na conexão com SQS | `LogService` → relança como `RuntimeException` | 500 Internal Server Error |
| JSON inválido na requisição | Spring (automático) | 400 Bad Request |

---

## Subscribers (Próximos Passos)

A parte de consumo da fila ainda não foi implementada. Exemplos de como seriam os Subscribers:

```java
@Component
public class DatabaseLogSubscriber {
    @SqsListener("logs-queue")
    public void process(LogEvent event) {
        // Persiste o evento no banco de dados
    }
}

@Component
public class AnalyticsSubscriber {
    @SqsListener("logs-queue")
    public void process(LogEvent event) {
        // Envia para sistema de analytics
    }
}
```

Cada Subscriber processa o mesmo evento de forma independente — sem conhecer o Publisher nem os outros Subscribers.

---

## Como Executar

**1. Configurar credenciais AWS (PowerShell)**
```powershell
$env:AWS_ACCESS_KEY_ID = "SUA_ACCESS_KEY"
$env:AWS_SECRET_ACCESS_KEY = "SUA_SECRET_KEY"
$env:AWS_REGION = "sa-east-1"
```

**2. Executar a aplicação**
```bash
./mvnw spring-boot:run
```

**3. Testar o endpoint**
```bash
curl -X POST http://localhost:8080/logs \
  -H "Content-Type: application/json" \
  -d '{"userId": "user123", "action": "LOGIN"}'
```

**4. Rodar os testes**
```bash
./mvnw test
```

---

## Stack

| Componente | Versão |
|-----------|--------|
| Java | 21 |
| Spring Boot | 4.0.6 |
| AWS SDK v2 (SQS) | 2.25.0 |
| Lombok | — |
| Mockito | — |
| H2 (testes) | 2.3.232 |
