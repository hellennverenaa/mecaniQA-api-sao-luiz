# MecaniQA — API (OAT 1, OAT 2, OAT 3 e OAT 4)

> **Equipe:** São Luiz  
> **Disciplina:** Desenvolvimento Web Orientado a Objetos (UniFTC)  
> **Professor / Avaliador:** Prof. Lucas Almeida Silva (`lasilva`)

---

## Sobre o Projeto

A **MecâniQA API** é uma solução de backend desenvolvida com **Java 21 e Spring Boot** para o gerenciamento de catálogos de autopeças, tabelas de serviços automotivos, pedidos de peças e ordens de serviço.

### Evolução Arquitetural por Etapa (OATs)

- **OAT 1:** Implementação inicial dos módulos de **Peças** e **Serviços** com persistência em memória, Singletons manuais nos repositórios e DTOs de entrada/saída.
- **OAT 2:** Acréscimo dos fluxos de **Pedidos de Peças** (com itens) e **Ordens de Serviço**, mantendo a separação em camadas.
- **OAT 3:** Substituição da persistência em memória por **MySQL com JDBC nativo e SQL manual**, estruturado no script [`sql/mecaniqa.sql`](sql/mecaniqa.sql).
- **OAT 4 (atual):** Migração do JDBC puro para **Spring Data JPA** e **Injeção de Dependências do Spring Boot**, com controle transacional (`@Transactional`) na camada de serviço e tratamento global de exceções (`@RestControllerAdvice`), preservando integralmente os contratos REST (rotas, DTOs e Status HTTP) das etapas anteriores.

---

## Arquitetura e Persistência na OAT 4

- **Stack principal:** Java 21, Spring Boot 4.1.0 (`spring-boot-starter-webmvc` e `spring-boot-starter-data-jpa`), MySQL Connector/J e Gradle Wrapper.
- **Banco de dados:** **MySQL**, com cinco tabelas definidas em [`sql/mecaniqa.sql`](sql/mecaniqa.sql):
  - `pecas` → entidade `Peca` (`@Enumerated(EnumType.STRING)` em `categoria`)
  - `servicos` → entidade `Servico`
  - `pedidos_pecas` → entidade `PedidoPecas` (`@OneToMany` com `cascade = CascadeType.ALL` e `orphanRemoval = true`)
  - `itens_pedido_peca` → entidade `ItemPedidoPeca` (`@ManyToOne` para `PedidoPecas` e `Peca`)
  - `ordens_servico` → entidade `OrdemServico`
- **Repositórios Spring Data JPA:** interfaces `@Repository` estendendo `JpaRepository<T, Long>` (`PecaRepository`, `ServicoRepository`, `PedidoPecasRepository` com `LEFT JOIN FETCH` em JPQL para evitar `LazyInitializationException`, e `OrdemServicoRepository`).
- **Camadas gerenciadas pelo Spring (DI via construtor):**
  - **Controllers (`@RestController`):** delegam exclusivamente aos respectivos Services, sem blocos `try/catch` locais.
  - **Services (`@Service`):** concentram regras de negócio, validações e delimitação transacional com `@Transactional` nos métodos de escrita.
  - **Mappers (`@Component`):** realizam a conversão entre entidades JPA e DTOs sem expor entidades diretamente na API.
- **Tratamento Global de Exceções:** [`GlobalExceptionHandler`](src/main/java/br/com/mecaniQA/api/exception/GlobalExceptionHandler.java) (`@RestControllerAdvice`) padroniza respostas de erro com `ErroResponseDTO`:
  - `400 Bad Request` — `DadosInvalidosException`
  - `404 Not Found` — `RecursoNaoEncontradoException`
  - `409 Conflict` — `DataIntegrityViolationException`
  - `500 Internal Server Error` — exceções inesperadas

---

## Histórico — Decisões das Etapas Anteriores (OAT 1 a OAT 3)

- **OAT 1 (em memória):** Repositórios sem gerenciamento do Spring, implementados com Singleton manual (`getInstance()`) e controle de concorrência com `synchronized`, além de isolamento de entrada/saída por DTOs.
- **OAT 3 (JDBC puro):** Acesso ao MySQL com `Connection`, `PreparedStatement`, `ResultSet`, `ConexaoMySql`, `Repository<T, ID>` e `*ResultSetMapper`, substituídos na OAT 4 por Spring Data JPA e beans gerenciados pelo Spring.

---

## Diagrama de Classes UML

O modelo estrutural de classes da API MecâniQA foi projetado em conformidade com as diretrizes do Barema Oficial:

![Diagrama de Classes UML](docs/diagrama-classes.png)

Arquivos de especificação:

- PlantUML: [`docs/diagrama-classes.puml`](docs/diagrama-classes.puml)
- Mermaid.js: [`docs/diagrama-classes.md`](docs/diagrama-classes.md)

---

## Mapeamento de Endpoints

### Catálogo de Peças (`/api/pecas`)

| Método   | Endpoint              |                Status HTTP                | Descrição / User Story                                   |
| :------- | :-------------------- | :---------------------------------------: | :------------------------------------------------------- |
| `POST`   | `/api/pecas`          |    `201 Created` / `400 Bad Request`      | **US01:** Cadastrar nova peça com categoria vinculada    |
| `GET`    | `/api/pecas`          |                 `200 OK`                  | **US02:** Listar todas as peças cadastradas              |
| `GET`    | `/api/pecas/{codigo}` |        `200 OK` / `404 Not Found`         | **US02:** Buscar peça pelo código identificador          |
| `PUT`    | `/api/pecas/{codigo}` | `200 OK` / `400 Bad Request` / `404 Not Found` | **US03:** Atualizar dados, estoques e preços de uma peça |
| `DELETE` | `/api/pecas/{codigo}` |     `204 No Content` / `404 Not Found`    | **US04:** Excluir registro de peça do catálogo           |

### Tabela de Serviços (`/api/servicos`)

| Método   | Endpoint                 |                Status HTTP                | Descrição / User Story                              |
| :------- | :----------------------- | :---------------------------------------: | :-------------------------------------------------- |
| `POST`   | `/api/servicos`          |    `201 Created` / `400 Bad Request`      | **US05:** Cadastrar novo serviço automotivo         |
| `GET`    | `/api/servicos`          |                 `200 OK`                  | **US06:** Listar todos os serviços disponíveis      |
| `GET`    | `/api/servicos/{codigo}` |        `200 OK` / `404 Not Found`         | **US06:** Buscar serviço por código identificador   |
| `PUT`    | `/api/servicos/{codigo}` | `200 OK` / `400 Bad Request` / `404 Not Found` | **US07:** Atualizar tempo estimado e custo tabelado |
| `DELETE` | `/api/servicos/{codigo}` |     `204 No Content` / `404 Not Found`    | **US08:** Excluir serviço do portfólio              |

### Pedidos de Peças (`/api/pedidos-pecas`)

| Método | Endpoint                              |                Status HTTP                | Descrição                                  |
| :----- | :------------------------------------ | :---------------------------------------: | :----------------------------------------- |
| `POST` | `/api/pedidos-pecas`                  |    `201 Created` / `400 Bad Request`      | Criar novo pedido de peças                 |
| `POST` | `/api/pedidos-pecas/{codigo}/itens`   | `200 OK` / `400 Bad Request` / `404 Not Found` | Adicionar peça e quantidade ao pedido      |
| `PUT`  | `/api/pedidos-pecas/{codigo}/status`  | `200 OK` / `400 Bad Request` / `404 Not Found` | Atualizar status do pedido de peças        |

### Ordens de Serviço (`/api/ordens-servico`)

| Método | Endpoint                              |                Status HTTP                | Descrição                                  |
| :----- | :------------------------------------ | :---------------------------------------: | :----------------------------------------- |
| `POST` | `/api/ordens-servico`                 |    `201 Created` / `400 Bad Request`      | Abrir nova ordem de serviço                |
| `PUT`  | `/api/ordens-servico/{codigo}/status` | `200 OK` / `400 Bad Request` / `404 Not Found` | Atualizar status da ordem de serviço       |

---

## Gestão Ágil do Projeto (Metodologia SCRUM / Kanban)

O ciclo de vida da sprint, o refinamento das User Stories e a esteira de Pull Requests foram planejados e acompanhados através do quadro oficial no Trello:

- **Quadro Kanban Oficial:** [Trello — MecâniQA São Luiz](https://trello.com/invite/b/6a81b5f9b503ae18be6d37dd/ATTI6238f37729b12c6eee23844d4da9c17139389109/mecaniqa-api-sao-luiz)

---

## Execução do Projeto

### Pré-requisitos

- **Java JDK 21** instalado (versão configurada no Gradle).
- **MySQL 8+** em execução localmente (ou via Docker).
- **Gradle Wrapper** (incluso no repositório).

### Configuração do Banco e Inicialização

1. Clonar o repositório oficial:
   ```bash
   git clone https://github.com/hellennverenaa/mecaniQA-api-sao-luiz.git
   cd mecaniQA-api-sao-luiz
   ```
2. Iniciar o MySQL e executar [`sql/mecaniqa.sql`](sql/mecaniqa.sql) para criar o banco `mecaniqa` e suas cinco tabelas.
   - **Somente se o banco já tiver sido criado anteriormente com a chave composta antiga**, execute uma vez [`sql/migracao-itens-pedido-peca.sql`](sql/migracao-itens-pedido-peca.sql). Não execute essa migração em instalações novas.
3. Configurar as variáveis de ambiente (valores padrão em [`src/main/resources/application.properties`](src/main/resources/application.properties): `jdbc:mysql://localhost:3306/mecaniqa?...`, usuário `root` e senha vazia) e iniciar a aplicação:
   ```bash
   export DB_URL='jdbc:mysql://localhost:3306/mecaniqa?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Sao_Paulo'
   export DB_USER='usuario_do_mysql'
   export DB_PASSWORD='senha_local'
   ./gradlew bootRun
   ```
   A API ficará disponível em `http://localhost:8080`.

### Testes Automatizados

Execute:
```bash
./gradlew test
```
No Windows:
```powershell
.\gradlew.bat test
```
O ambiente de testes usa banco H2 em memória no modo MySQL (configurado em [`src/test/resources/application.properties`](src/test/resources/application.properties)) e suporta testes de integração com MySQL via Testcontainers quando Docker estiver disponível.
