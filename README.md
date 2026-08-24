# Spring AI Budget Assistant

API de orçamento pessoal com um assistente de voz baseado em IA, construída com **Spring Boot 4** e
**Spring AI 2.0**. Este projeto foi desenvolvido como entrega do desafio de projeto *"Desenvolvendo
sua API Inteligente com Reconhecimento de Fala e Spring Boot"* da trilha Java Back-end (DIO / Santander
Bootcamp 2026), usando como referência o projeto do módulo
[`05-spring-ai`](https://github.com/digitalinnovationone/dio-spring-boot-learning-track/blob/main/05-spring-ai/README.md).

## O que o projeto faz

A API permite registrar e consultar transações financeiras (receitas e despesas) de duas formas:

1. **REST tradicional** — endpoints JSON para criar, listar, filtrar e resumir transações.
2. **Comando de voz** — o cliente envia um arquivo de áudio; a API:
   1. transcreve o áudio em texto (Whisper, via Spring AI);
   2. envia o texto para um modelo de linguagem (`ChatClient`) com **Tool Calling** habilitado;
   3. o modelo decide qual ferramenta chamar (registrar transação, listar transações ou obter um
      resumo financeiro) e a ferramenta executa o caso de uso real da aplicação;
   4. o modelo gera uma resposta em linguagem natural, que pode ser devolvida como texto ou como
      áudio (texto-para-fala, via OpenAI TTS).

## Arquitetura

O código segue **Arquitetura Hexagonal (Ports & Adapters) / Clean Architecture**: o domínio não
conhece Spring, JPA ou o Spring AI — tudo isso entra através de *ports* implementados por *adapters*.

```
src/main/java/dio/springai/
├── domain/                    # Núcleo — sem dependências de framework
│   ├── model/                 # Transaction, TransactionType, TransactionFilter, TransactionSummary
│   ├── exception/             # InvalidTransactionException, TransactionNotFoundException
│   └── port/
│       ├── in/                # Casos de uso (o que a aplicação oferece)
│       └── out/                # Contratos que a aplicação precisa (repositório, IA, áudio)
├── application/service/       # Implementação dos casos de uso (orquestração)
├── adapter/
│   ├── in/
│   │   ├── web/                # Controllers REST + DTOs + exception handler
│   │   └── ai/                 # TransactionAssistantTools (@Tool) — a IA "entra" pela aplicação
│   └── out/
│       ├── persistence/        # JPA (Entity, Repository, Specification)
│       └── ai/                 # Adapters para ChatClient, transcrição e TTS da OpenAI
└── config/                     # Configuração do ChatClient (system prompt + tools)
```

**Por que assim?** Trocar o H2 por Postgres, ou a OpenAI por outro provedor, significa escrever um
novo adapter — nenhuma linha do domínio ou dos casos de uso muda. Os testes de `application/service`
também não precisam de Spring nem de banco: são apenas objetos Java com mocks dos ports.

## Tecnologias utilizadas

- **Java 25** / **Spring Boot 4.1**
- **Spring AI 2.0** — `ChatClient`, Tool Calling (`@Tool`/`@ToolParam`), `OpenAiAudioTranscriptionModel`
  (Whisper) e `TextToSpeechModel` (TTS)
- **Spring Data JPA** + **H2** (banco em memória, ideal para rodar localmente sem configuração)
- **Bean Validation** (`spring-boot-starter-validation`)
- **JUnit 5**, **Mockito**, **AssertJ**, `@WebMvcTest`

## Como executar

1. Exporte sua chave da OpenAI (necessária apenas para os endpoints de voz — os endpoints de
   transação funcionam sem ela):

   ```bash
   export OPENAI_API_KEY="sua-chave-aqui"
   ```

2. Rode a aplicação:

   ```bash
   ./gradlew bootRun
   ```

3. A API sobe em `http://localhost:8080`. O console do H2 fica disponível em `/h2-console`
   (JDBC URL: `jdbc:h2:mem:budgetdb`).

Para rodar os testes automatizados:

```bash
./gradlew test
```

## Como testar o fluxo principal

### 1. Transações via REST (não precisa de chave de IA)

```bash
# Criar uma despesa
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Mercado","amount":150.00,"type":"EXPENSE","category":"alimentação","occurredOn":"2026-08-20"}'

# Criar uma receita
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Salário","amount":3000.00,"type":"INCOME","category":"trabalho"}'

# Listar (com filtros opcionais: type, category, from, to)
curl "http://localhost:8080/api/v1/transactions?category=alimentação"

# Resumo financeiro (saldo + totais por categoria)
curl http://localhost:8080/api/v1/transactions/summary

# Buscar por id
curl http://localhost:8080/api/v1/transactions/{id}
```

Esse fluxo foi validado manualmente durante o desenvolvimento: criação, listagem, filtro por
categoria, resumo, busca por id, erro 404 para id inexistente e erro 400 para dados inválidos
(descrição em branco, valor negativo) todos responderam como esperado.

### 2. Comando de voz (precisa da `OPENAI_API_KEY`)

```bash
# Resposta em texto
curl -X POST http://localhost:8080/api/v1/voice-commands \
  -F "audio=@comando.mp3"

# Resposta falada (retorna um arquivo audio/mpeg)
curl -X POST http://localhost:8080/api/v1/voice-commands/speech \
  -F "audio=@comando.mp3" \
  -o resposta.mp3
```

Exemplos de comandos de voz que o assistente entende: *"Gastei 50 reais no mercado"*, *"Recebi
2000 reais de salário"*, *"Qual o meu saldo esse mês?"*, *"Quanto eu gastei com transporte?"*.

## Melhorias implementadas em relação ao projeto base

O projeto de referência do módulo já cobre o fluxo essencial (áudio → texto → IA → tool calling →
persistência → resposta). A partir dele, as evoluções implementadas nesta versão foram:

1. **Arquitetura Hexagonal explícita** — o projeto base organiza o código em
   `domain / application / infrastructure`; aqui foi dado um passo além, com *ports* de entrada e
   saída explícitos (`domain/port/in`, `domain/port/out`), deixando muito claro qual é o contrato
   que cada adapter precisa satisfazer e facilitando trocar qualquer peça de infraestrutura sem
   tocar em regra de negócio.
2. **Nova consulta financeira**: além de registrar e listar transações, o assistente ganhou uma
   ferramenta de **resumo financeiro** (`getFinancialSummary`) que calcula saldo, total de receitas,
   total de despesas e o total por categoria — tanto pela API REST (`GET /transactions/summary`)
   quanto por voz ("qual o meu saldo?").
3. **Validações de domínio antes de persistir**: `Transaction` é uma classe imutável que valida,
   na criação, que a descrição e a categoria não estão em branco, que o valor é positivo e que a
   data não está no futuro — lançando `InvalidTransactionException`, traduzida pelo
   `GlobalExceptionHandler` em uma resposta HTTP 400 com mensagem clara.
4. **Testes automatizados** dos três fluxos principais: validação e cálculo de resumo
   (`TransactionServiceTest`), orquestração do comando de voz com todos os ports mockados
   (`VoiceCommandServiceTest`) e o contrato REST (`TransactionControllerTest`, com `@WebMvcTest`).

## O que eu aprendi

- Como conectar Tool Calling do Spring AI a casos de uso reais de uma aplicação sem deixar a
  camada de domínio depender do framework de IA — os métodos `@Tool` são só mais um adapter de
  entrada, no mesmo nível dos controllers REST.
- Que separar bem os *ports* de entrada (o que a aplicação oferece) dos de saída (o que ela
  precisa de fora) torna trivial testar a orquestração do comando de voz sem nenhuma chamada real
  a um provedor de IA.
- Detalhes específicos do Spring AI 2.0: o uso de `ChatClient.Builder` com `.defaultTools(...)`,
  a diferença entre o `OpenAiAudioTranscriptionModel` (ainda específico do provedor) e o
  `TextToSpeechModel` (interface já genérica), e como validar tudo isso compilando e rodando a
  aplicação de ponta a ponta em vez de confiar só na documentação.
