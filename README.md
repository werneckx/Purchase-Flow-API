# Purchase Flow API

## Objetivo da aplicação

A **Purchase Flow API** é um projeto acadêmico (desafio da DIO) desenvolvido em Java 17 e Spring Boot para gerenciar solicitações de compra com um fluxo de aprovação hierárquico e cumulativo. Ao criar uma solicitação, ela é submetida automaticamente à cadeia de aprovação configurada e tem seu status final persistido no banco de dados.

## Tecnologias utilizadas

- Java 17
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- H2 Database (em memória)
- Maven (com Maven Wrapper)
- Jakarta Bean Validation
- JUnit 5 e Mockito
- SLF4J (logging)

## Funcionalidades

- Criar solicitações de compra e executá-las automaticamente pelo fluxo de aprovação.
- Listar solicitações de compra cadastradas.
- Consultar solicitação de compra por ID.
- Verificar o status da aplicação via endpoint de health check.
- Validar dados de entrada e padronizar respostas de erro.

## Arquitetura do projeto

A aplicação está organizada em camadas, separando responsabilidades entre API, regras de negócio, fluxo de aprovação e persistência:

```text
br.com.edson.purchaseflowapi
├── approval
│   ├── ApprovalChainConfig: configuração Spring (@Configuration / @Bean) que monta a cadeia única.
│   ├── ApprovalStrategy: interface que define o contrato de obrigatoriedade e alçada.
│   ├── handler
│   │   ├── ApprovalHandler: interface da cadeia de responsabilidade.
│   │   ├── AbstractApprovalHandler: classe base com o fluxo comum de validação, execução e encaminhamento.
│   │   ├── ApprovalResult: enum com os resultados possíveis (APPROVED, REJECTED, PENDING, NO_AUTHORITY).
│   │   ├── SupervisorApprovalHandler
│   │   ├── ManagerApprovalHandler
│   │   ├── DirectorApprovalHandler
│   │   └── CEOApprovalHandler
│   └── strategy
│       ├── SupervisorApprovalStrategy
│       ├── ManagerApprovalStrategy
│       ├── DirectorApprovalStrategy
│       └── CEOApprovalStrategy
├── controller: endpoints REST (PurchaseRequestController e HealthController).
├── dto: objetos de entrada e saída da API.
├── entity: entidade PurchaseRequest e enum PurchaseStatus (PENDING, APPROVED, REJECTED).
├── exception: exceção customizada e GlobalExceptionHandler com ApiErrorResponse.
├── repository: acesso a dados via Spring Data JPA.
└── service: PurchaseRequestService, integrando o fluxo de aprovação e a persistência.
```

## Padrões de projeto aplicados

### Strategy

O padrão **Strategy** encapsula as regras de participação e alçada financeira de cada aprovador por meio da interface `ApprovalStrategy`:

- `getApproverName()`: retorna o nome do nível aprovador.
- `isApprovalRequired(BigDecimal amount)`: indica se a aprovação daquele nível é obrigatória para o valor informado.
- `canApprove(BigDecimal amount)`: indica se aquele nível possui alçada para finalizar a aprovação do valor informado.

Cada estratégia (`SupervisorApprovalStrategy`, `ManagerApprovalStrategy`, `DirectorApprovalStrategy` e `CEOApprovalStrategy`) conhece apenas a própria regra, sem depender das demais.

### Chain of Responsibility

O padrão **Chain of Responsibility** encadeia os aprovadores na ordem `Supervisor → Gerente → Diretor → CEO`, configurada em um único ponto por `ApprovalChainConfig`:

- `ApprovalHandler` define o contrato (`setNext` e `handle`).
- `AbstractApprovalHandler` concentra a lógica compartilhada: valida solicitação/valor, verifica se a aprovação é obrigatória, executa a aprovação individual via `executeApproval`, interrompe o fluxo em caso de resultado diferente de `APPROVED` (`REJECTED` ou `PENDING`), encerra com `APPROVED` se o nível tiver alçada ou encaminha para o próximo handler.
- Caso o fim da cadeia seja alcançado sem alçada suficiente, o retorno é `ApprovalResult.NO_AUTHORITY` (nunca `APPROVED`).
- Os handlers concretos (`SupervisorApprovalHandler`, `ManagerApprovalHandler`, `DirectorApprovalHandler` e `CEOApprovalHandler`) recebem sua `ApprovalStrategy` por construtor.

## Regras cumulativas de aprovação

A aprovação é **cumulativa**: todos os níveis obrigatórios até a alçada necessária precisam aprovar a solicitação.

| Valor da compra | Aprovações obrigatórias |
|---|---|
| Até R$ 1.000,00 | Supervisor |
| Acima de R$ 1.000,00 até R$ 10.000,00 | Supervisor → Gerente |
| Acima de R$ 10.000,00 até R$ 50.000,00 | Supervisor → Gerente → Diretor |
| Acima de R$ 50.000,00 | Supervisor → Gerente → Diretor → CEO |

Regras adicionais:

- O Supervisor sempre participa do processo.
- O CEO é a autoridade máxima, sem limite financeiro superior.
- Qualquer retorno diferente de `APPROVED` (`REJECTED` ou `PENDING`) interrompe imediatamente a cadeia, impedindo a execução dos níveis seguintes.
- O `PurchaseRequestService` converte o `ApprovalResult` em `PurchaseStatus` (`APPROVED` → `APPROVED`, `REJECTED` → `REJECTED`, `PENDING` ou `NO_AUTHORITY` → `PENDING`) e persiste o resultado no banco H2.

## Simulação automática das aprovações e limitações

Por se tratar de um projeto acadêmico, o método `executeApproval(PurchaseRequest)` em `AbstractApprovalHandler` **simula a aprovação retornando `ApprovalResult.APPROVED` automaticamente**.

Limitações atuais:

- Não há integração com aprovadores humanos nem endpoints para aprovar/rejeitar manualmente.
- Não há autenticação, autorização ou controle de perfis de usuário.
- Não há envio de notificações ou histórico detalhado de auditoria por aprovador.
- O banco de dados H2 é em memória, portanto os dados são perdidos ao reiniciar a aplicação.
- O comportamento de rejeição, pendência e ausência de alçada é exercitado por meio de testes automatizados (Mockito).

## Endpoints

| Método | Endpoint | Função |
|---|---|---|
| GET | `/api/health` | Verifica o status da aplicação |
| POST | `/api/purchase-requests` | Cria uma solicitação, executa o fluxo de aprovação e persiste o status |
| GET | `/api/purchase-requests` | Lista todas as solicitações |
| GET | `/api/purchase-requests/{id}` | Consulta uma solicitação por ID |

## Como executar

### Pré-requisitos

- Java 17 ou superior.

### Executando a aplicação

1. Clone o repositório:
   ```bash
   git clone https://github.com/werneckx/Purchase-Flow-API.git
   ```
2. Entre na pasta do projeto:
   ```bash
   cd Purchase-Flow-API
   ```
3. Execute a aplicação:
   - Windows (PowerShell):
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - Linux / macOS:
     ```bash
     ./mvnw spring-boot:run
     ```

A aplicação estará disponível em: `http://localhost:8080`

### Executando os testes

- Windows (PowerShell):
  ```powershell
  .\mvnw.cmd clean test
  ```
- Linux / macOS:
  ```bash
  ./mvnw clean test
  ```
