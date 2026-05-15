# Flyway migration — o que é e como funciona

## Projeto todo-list + PostgreSQL (Flyway 10+)

Desde o **Flyway 10**, o artefato `flyway-core` sozinho **não** inclui todos os dialetos de banco. Para **PostgreSQL** é obrigatório declarar **`flyway-database-postgresql`** ao lado do **`spring-boot-starter-flyway`**. Sem isso o Flyway pode falhar com:

`FlywayException: Unsupported Database: PostgreSQL …`

### Dependências Maven (`pom.xml`)

Use o **Spring Boot parent** (`spring-boot-starter-parent`) para o BOM definir versões compatíveis de `flyway-core` / `flyway-database-postgresql`. Trecho típico **deste projeto**:

```xml
<!-- Flyway integrado ao Spring Boot -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-flyway</artifactId>
</dependency>
<!-- Flyway 10+: dialeto PostgreSQL (obrigatório para migrations em PG) -->
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-postgresql</artifactId>
</dependency>

<!-- Driver JDBC (conexão com o banco onde o Flyway roda as migrations) -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Outros bancos:** o Flyway também expõe módulos separados, por exemplo **`flyway-database-oracle`** para Oracle. A ideia é a mesma: colocar o artefato do dialeto junto ao `spring-boot-starter-flyway`.

## O que é o Flyway

**Flyway** é uma ferramenta de **migração de banco de dados**: ela executa scripts versionados (em geral **SQL**) que criam ou alteram tabelas, índices, constraints etc., de modo **ordenado**, **auditável** e **reprodutível**.

No ecossistema Java / Spring Boot, o Flyway costuma rodar **na subida da aplicação** (antes ou junto da inicialização do JPA), garantindo que o schema do PostgreSQL esteja sempre alinhado às versões que o projeto declara no código-fonte.

---

## O que é uma “migration”

Uma **migration** é **um arquivo** com uma mudança de schema (às vezes também dados):

- exemplo: criar a tabela `TB_TODO`;
- outro arquivo: acrescentar coluna em uma tabela;
- outro: criar índice ou foreign key.

Cada arquivo recebe uma **versão** no nome, para que o Flyway saiba **em que ordem** aplicar as mudanças e **quais já foram aplicadas**.

No padrão comum:

| Padrão de nome       | Significado principal                          |
|----------------------|------------------------------------------------|
| `V1__descricao.sql`  | primeira versão (número cresce: V2, V3, …)      |
| `R__ sempre.sql` (R) | “repeatable”: reexecutável se o conteúdo mudar |

Neste projeto, as migrações ficam em:

`src/main/resources/db/migration/`

Por exemplo:

`V1__create_tb_todo.sql`

- **`V1`**: versão 1 (obrigatório ser único e crescente nos arquivos `V`).  
- **`__`** (dois underscores): separador obrigatório após o número de versão.  
- **`create_tb_todo`**: texto descritivo (facilita leitura no Git e na equipe).

**Importante:** depois que uma migration **`V*_`** já foi aplicada em um ambiente **em produção**, em geral **não se edita** o mesmo arquivo: cria-se um **`V2__...`** com a alteração. Assim você mantém histórico e evita “drift” entre bases.

---

## Como o Flyway sabe o que já rodou

O Flyway mantém uma tabela própria no banco (**histórico**), chamada algo como **`flyway_schema_history`** (dependendo da versão/configuração). Nela ficam registros das migrations **já executadas**:

- nome do script  
- checksum (para detectar alteração em scripts “repeatable” ou problemas em fluxos específicos)  
- momento da execução  
- estado (sucesso/erro, conforme o caso)

Ao subir a aplicação de novo:

1. O Flyway lê os arquivos em `classpath:db/migration`.  
2. Compara com a tabela de histórico.  
3. Executa apenas as migrações **ainda não aplicadas**, na ordem correta.

Se algo falhar, a execução **para**: é preciso corrigir e tratar conforme política da equipe (às vezes com reparo manual ou migração de correção).

---

## Relação com o Spring Boot neste projeto

No `application.properties`:

- **`spring.jpa.hibernate.ddl-auto=validate`**: o **Hibernate não cria/atualiza** tabelas sozinho; só **confere** se o mapeamento das entidades bate com o que existe no PostgreSQL.

- **`spring.flyway.locations=classpath:db/migration`**: indica onde estão os scripts.

- **`spring.flyway.baseline-on-migrate=true`**: em bases já existentes, pode marcar baseline para compatibilização (útil quando se introduz Flyway em um BD que já tinha objetos criados antes).

Fluxo típico ao iniciar:

1. Conexão com o PostgreSQL.  
2. Flyway aplica (se necessário) `V1__`, `V2__`, …  
3. JPA faz `validate` sobre o schema resultante.

Assim o **schema é dono das migrations Flyway**, e o **código JPA só documenta/valida** o modelo aplicado ao banco.

---

## Fluxo mental do desenvolvedor

1. Você altera ou cria modelo de dados (entidade Java + regra de negócio).  
2. Você acrescenta (ou atualiza apenas em dev, com cuidado) um arquivo **`Vx__algo.sql`** com o DDL necessário em PostgreSQL.  
3. Sobe o app em dev: Flyway roda automaticamente.  
4. Os commits levam migrations junto → **CI/CD e produção** recebem o mesmo histórico e o mesmo resultado de schema.

---

## Resumo em uma frase

**Flyway migration** é o **conjunto versionado de scripts SQL** aplicados pelo Flyway ao banco para evoluir o schema com **histórico, ordem garantida e repetição segura entre ambientes** — neste projeto: `spring-boot-starter-flyway` **+** `flyway-database-postgresql`, driver JDBC e a pasta **`db/migration`**.
