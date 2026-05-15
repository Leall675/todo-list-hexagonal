# Arquitetura do projeto **todo-list**

Este documento descreve como o código está organizado hoje e o **papel de cada camada**, no estilo **hexagonal (portas e adaptadores)** com Spring Boot, JPA, PostgreSQL e Flyway.

---

## Visão em uma frase

O **núcleo** (`application`) define **casos de uso** e **contratos** (portas); os **adaptadores** (`adapters`) traduzem HTTP e banco de dados para esse núcleo **sem** misturar REST ou JPA dentro das regras centrais.

```
[ Cliente HTTP ] → adapters.in → application (portas + caso de uso + domínio model) → adapters.out → PostgreSQL
```

A **direção das dependências** sempre aponta **para dentro**: adaptadores dependem de interfaces da aplicação, nunca o contrário.

---

## Mapa de pacotes (`com.leall.todo_list`)

| Pacote | Conteúdo típico |
|--------|------------------|
| `TodoListApplication.java` | Entrada do Spring Boot; arranque do contexto e auto-configuração (escaneia subpacotes). |
| `application.core.domain` | Modelo de domínio usado pelos casos de uso (ex.: entidade anêmica `Todo`). |
| `application.ports.in` | **Porta de entrada**: o que o mundo externo pode **pedir** à aplicação (ex.: `TodoInputPort`). |
| `application.ports.out` | **Porta de saída**: o que a aplicação **precisa do mundo externo** (ex.: persistir — `TodoPersistenceOutputPort`). |
| `application.core.usecase` | **Implementação do caso de uso** (ex.: `TodoUseCase` como `@Service`), orquestra domínio + portas de saída. |
| `adapters.in.controller` | REST: mapeia URLs/HTTP e chama a porta de entrada. |
| `adapters.in.dto` | Contrato JSON de entrada (ex.: `TodoRequest`). |
| `adapters.in.converter` | Conversão **HTTP ↔ domínio** (ex.: `TodoRequest` → `Todo`). |
| `adapters.out.repository` | Persistência: implementa porta de saída; usa Spring Data + JPA. |
| `adapters.out.entity` | Entidade JPA / tabela (`TodoEntity`), separada do modelo de domínio se desejar isolamento ORM. |

---

## O que cada camada faz (eficientemente)

### 1. `application.core.domain` — modelo de negócio

- Representa o conceito **Todo** (campos como texto, concluído, data de criação).
- **Sem** `@RestController`, **sem** `@Entity` aqui (o ORM fica no adaptador).
- Objetivo: tipos estáveis que circulam pelas **portas** e pelo **caso de uso**.

### 2. `application.ports.in` — porta de entrada

- **Interfaces** que descrevem **comandos/consultas** expostos aos adaptadores de entrada (REST, filas, etc.).
- Exemplo: `TodoInputPort.save(Todo)` — o controller **só** depende disso, não do serviço concreto pelo nome da implementação (o Spring injeta a implementação).

### 3. `application.ports.out` — porta de saída

- **Interfaces** que descrevem o que a aplicação **precisa persistir ou chamar** sem saber se é PostgreSQL, arquivo ou outra API.
- Exemplo: `TodoPersistenceOutputPort.save(Todo)`.

### 4. `application.core.usecase` — caso de uso (orquestração)

- Implementa a **porta de entrada** (`implements TodoInputPort`).
- Contém a **lógica do fluxo**: ex. definir `createdAt` antes de salvar e delegar ao port de persistência.
- É um `@Service`; **único lugar** onde se concentram regras de orquestração desse caso de uso (mantendo modelo e portas como contratos claros).

### 5. `adapters.in` — adaptadores de entrada (driving)

- **Traduzem o mundo exterior** para o núcleo.
- **Controller**: valida entrada (`@Valid`), converte DTO → domínio, chama `TodoInputPort`.
- **DTO / Converter**: tradução estrutural do contrato HTTP; evita que detalhes de JSON vazem sem controle pelo núcleo.

### 6. `adapters.out` — adaptadores de saída (driven)

- **Traduzem o núcleo para tecnologia concreta** (PostgreSQL via JPA).
- **Implementam** `TodoPersistenceOutputPort` (ex.: `TodoPersistenceAdapter`).
- **Spring Data** (`TodoRepository`) e **`TodoEntity`** ficam aqui — detalhes de mapeamento tabela/coluna.

---

## Fluxo exemplo: criar Todo (POST)

1. **`TodoController`** recebe `TodoRequest`, valida.
2. **`TodoConverter`** monta um `Todo` mínimo a partir do request.
3. **`TodoInputPort.save`** → na prática **`TodoUseCase.save`**: aplica regra de `createdAt` e chama **`TodoPersistenceOutputPort.save`**.
4. **`TodoPersistenceAdapter`** converte `Todo` → `TodoEntity` e grava via **`TodoRepository`**.

Nenhuma camada “pula” o núcleo: REST não chama repositório direto.

---

## Infraestrutura ao redor (não são “camadas” de negócio, mas fazem parte do sistema)

| Recurso | Função |
|---------|--------|
| **PostgreSQL** | Armazena dados reais da aplicação. |
| **Flyway** (`src/main/resources/db/migration`) | Versiona e aplica DDL (criação/evolução de tabelas como `TB_TODO`) ao subir a app, com histórico no banco. |
| **`spring.jpa.hibernate.ddl-auto=validate`** | Hibernate só **valida** se mapeamentos JPA batem com o schema já criado pelo Flyway; não redefine tabela em produção por “update” oculto. |
| **`docker-compose.yml`** (se usado) | Sobe Postgres com usuário/database alinhados à URL do `application.properties`. |

Para detalhes só do Flyway, veja `docs/flyway-migration.md`.

---

## Diagrama textual do fluxo de dependência

```
                    ┌─────────────────────────────────────┐
  HTTP              │  adapters.in (controller, dto,      │
  ───────────────►  │           converter)               │
                    └─────────────────┬───────────────────┘
                                      │ usa TodoInputPort
                                      ▼
                    ┌─────────────────────────────────────┐
                    │  application                        │
                    │  • ports.in / ports.out (interfaces)│
                    │  • usecase (TodoUseCase)            │
                    │  • core.domain (Todo)               │
                    └─────────────────┬───────────────────┘
                                      │ TodoPersistenceOutputPort
                                      ▼
                    ┌─────────────────────────────────────┐
                    │  adapters.out (adapter, entity,     │
                    │            JpaRepository)           │
                    └─────────────────┬───────────────────┘
                                      │
                                      ▼
                              PostgreSQL
```

---

## Referência rápida: arquivo → responsabilidade

| Arquivo / tipo | Camada lógica |
|----------------|---------------|
| `Todo.java` (em `application.core.domain`) | Modelo usado pelos casos de uso |
| `TodoInputPort`, `TodoPersistenceOutputPort` | Contratos (portas) |
| `TodoUseCase` | Caso de uso concreto |
| `TodoController`, `TodoRequest`, `TodoConverter` | Entrada REST |
| `TodoPersistenceAdapter`, `TodoEntity`, `TodoRepository` | Saída persistência |
| `V1__create_tb_todo.sql` | Schema versionado (Flyway) |

---

*Documento alinhado à estrutura atual do repositório **todo-list**.*
