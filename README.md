# Purchase Flow API

## Sobre o projeto
Esse projeto tem como objetivo criar uma API de um WorkFlow de Compras. Seu objetivo é gerenciar solicitações de compra, servindo como base para a implementação de um fluxo estruturado de aprovação.

## Tecnologias utilizadas
- Java 17
- Spring Boot
- Spring Data JPA
- H2 Database
- Maven
- Jakarta Bean Validation

## Funcionalidades
- Criar solicitações de compra.
- Listar solicitações de compra.
- Consultar solicitação por ID.
- Validar dados de entrada.
- Tratar erros e exceções.

## Arquitetura do projeto

O projeto está organizado em camadas, separando as responsabilidades de cada parte da aplicação:

```text
br.com.edson.purchaseflowapi
├── controller: recebe as requisições HTTP e direciona as operações para a camada de serviço.
├── dto: define os objetos utilizados para receber e retornar dados da API.
├── entity: contém as entidades que representam os dados persistidos no banco de dados.
├── repository: realiza o acesso ao banco de dados por meio do Spring Data JPA.
├── service: concentra as regras de negócio e coordena as operações da aplicação.
└── exception: contém as classes responsáveis pelo tratamento e pela padronização das exceções.
```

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
   cd Purchase-Flow-Api
    ```
3. Execute a aplicação:
    ```bash
   .\mvnw.cmd spring-boot:run
    ```
   
A aplicação estará disponível em: http://localhost:8080

## Endpoints

| Método | Endpoint | Função |
|---|---|---|
| POST | `/api/purchase-requests` | Criar solicitação |
| GET | `/api/purchase-requests` | Listar solicitações |
| GET | `/api/purchase-requests/{id}` | Consultar por ID |

## Próximas implementações

- Implementação de testes automatizados com JUnit e Mockito.
- Criação do fluxo de aprovação de solicitações.
- Implementação do padrão Strategy para regras de aprovação.
- Implementação do padrão Chain of Responsibility para encaminhamento das aprovações.
- Implementação do padrão Factory Method para criação dos fluxos de aprovação.