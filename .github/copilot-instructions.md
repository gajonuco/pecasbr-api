# Instruções do repositório — pecasbr-api

Backend (API REST) de um e-commerce de moda feminina: catálogo com variações e estoque, conta de cliente, pedidos, pagamento via Asaas, notificações (Firebase, WebSocket, Telegram) e agente de atendimento com IA. Os repositórios `pecasbr-loja` e `pecasbr-admin` consomem esta API: mudanças em rotas, DTOs, status de pedido ou regras de acesso afetam os dois, então destaque-as no resumo.

## Idioma
- Explique, comente e escreva commits e PRs em português do Brasil. Nomes de domínio ficam em português (`Pedido`, `Peca`, `inserirPedido`); termos técnicos, em inglês.

## Stack e comandos
- Java 21, Spring Boot 3.4.3, Maven (use sempre `./mvnw`), Spring Data JPA/Hibernate, MySQL, Spring Security com JWT, Bean Validation, springdoc.
- Testes: `./mvnw -B test` (JUnit 5 + Mockito). Só `PecasBrApplicationTest` sobe o contexto e precisa de MySQL local (`db_projetoreal_test`) e da variável `TEST_DB_PASSWORD`.
- Lint: `./mvnw -B checkstyle:check` (Google Checks). É informativo: o CI não falha por ele.
- Executar: `./mvnw spring-boot:run` (perfil `dev`, porta 8080). A configuração vem de variáveis de ambiente ou do `.env`; o modelo está em `src/main/resources/application.properties.example`.
- CI (`.github/workflows/ci.yml`): compila, sobe MySQL, roda os testes e o Checkstyle.

## Arquitetura (pacote `com.gajonuco.pecasbr`)
`controller` → `service` → `dao` (interfaces `JpaRepository`, nome terminado em `DAO`) → `model` (entidades JPA). Também: `dto`, `integration` (Asaas), `security` (JWT, `TokenFilter`, `MyWebApplicationSecurityConfig`), `config`, `exception`.
- O controller só traduz HTTP; a regra de negócio fica no service ou no modelo.
- Serviços antigos usam `I<Nome>Service` + `<Nome>ServiceImpl`; os novos têm sido classes diretas (`AgenteService`). Ao estender um serviço existente, siga o padrão dele.

## Padrão alvo: use em código novo
- Injeção por construtor, com campos `private final` (ex.: `AgenteService`).
- DTOs como `record`, com Bean Validation e `@Valid` no controller (ex.: `AgenteMensagemRequest`, `CriarPedidoDTO`).
- Valores monetários sempre em `BigDecimal`.
- Pedidos são criados por `Pedido.novoPedido(...)`.
- Log com SLF4J (`LoggerFactory`). Nada de `System.out` nem `printStackTrace`. Não logue tokens, senhas, CPF nem conversas do agente.
- Não engula exceções nem use `return null` para sinalizar erro: lance uma exceção específica (ver `exception/`) ou registre em log e responda com o status HTTP adequado.

## Dívida conhecida: não replique e não corrija fora do escopo da tarefa
`@Autowired` em campo; `catch (Exception)` com `printStackTrace`; `return null` em erro (`PedidoServiceImpl`); regra de negócio em controller (`PedidoController`); `@CrossOrigin` aberto em alguns controllers; status de `Pedido` como constantes `int`; `logRequestsAndResponses(true)` em `GeminiConfig`; webhook legado `/webhook` sem validação (`IntegracaoController`); `ddl-auto=update` em `prod`.
Se a tarefa tocar uma dessas áreas, melhore só o trecho alterado e avise no resumo. Refatoração ampla vira issue própria.

## Segurança
- Nunca escreva segredos (senhas, chaves, tokens, `.env`, `service-account.json`) em código, properties, workflows, testes, exemplos ou documentação. Use `${VARIAVEL}`. Valores de teste devem ser inertes e óbvios.
- A autorização fica em `MyWebApplicationSecurityConfig` (`hasRole`/`hasAnyRole`). Rota nova exige decidir o papel explicitamente e ter teste. Nunca use `permitAll` sem confirmação.
- Há dois logins separados: equipe (`Usuario`, papéis `ADMIN`/`VENDEDOR`) e cliente (`Cliente`, papel `CLIENTE`). Não os misture (ADR 0003).
- O webhook `/webhook/asaas` valida o header `asaas-access-token` em tempo constante (ADR 0001). Não enfraqueça isso.
- Mudanças em `security/`, JWT, pagamento/Asaas e migrations: destaque no resumo e no PR como área sensível.

## Banco de dados
- Não há Flyway nem Liquibase. Mudança de schema = alteração na entidade + script SQL numerado em `docs/migrations/` (modelo: `003_endereco_cliente.sql`), aplicado manualmente.
- `dev` usa `ddl-auto=validate`: a aplicação não sobe se o banco divergir das entidades. `test` usa `create-drop` e `prod` usa `update`. Não altere `ddl-auto`.

## Testes
- Services e modelos: `@ExtendWith(MockitoExtension.class)`. Controllers: `@WebMvcTest` + `@MockitoBean` (ver `AgenteControllerTest`) ou Mockito puro (ver `PedidoControllerTest`).
- Métodos de teste em português, descrevendo o comportamento (`deveCriarPedidoParaRetirada`, `naoDevePermitirClienteNulo`). Asserções com `org.junit.jupiter.api.Assertions`.
- Mudança de regra de negócio, rota ou permissão acompanha teste. Em correção de bug, escreva antes um teste que reproduz a falha.

## Agente de IA (Gemini + LangChain4j)
`AgenteController` (`POST /agente/mensagem`, público) → `AgenteService` → `GeminiAssistant` (prompt de sistema em `@SystemMessage`) + `CatalogoTools`. No desenho atual o agente só lê o catálogo e sugere ações; quem as executa é o frontend. Mantenha isso. Mudar o prompt ou as tools altera o comportamento em produção: descreva a mudança e ajuste `CatalogoToolsTest` e `AgenteControllerTest`.

## Mudanças que envolvem API e loja
- Repositórios: `gajonuco/pecasbr-api` (dono do contrato) e `gajonuco/pecasbr-loja`.
- A issue principal fica neste repositório. Se a tarefa também exigir mudança na loja, diga isso no plano e na própria issue.
- Contrato: rotas, DTOs, enums, erros e permissões. Mudar qualquer um deles pode quebrar a loja (e o `pecasbr-admin`) — confira o código consumidor quando estiver acessível (geralmente clonado ao lado deste repositório); se não conseguir ler, pergunte. Nunca presuma o que o outro lado espera.
- Edite apenas este repositório. O que precisar mudar na loja vira pendência na issue já existente ou uma nova issue ligada a ela (mostre o texto antes de publicar).
- Diga no plano e no PR a ordem de implantação (API primeiro, loja depois, ou os dois juntos) e se a mudança quebra a loja na versão atual antes dela ser atualizada.

## Fluxo de trabalho
- Antes de implementar algo não trivial, apresente um plano curto (arquivos afetados, riscos, testes) e espere aprovação. Em dúvida sobre o requisito, pergunte.
- Faça mudanças pequenas e focadas. Não reformate nem renomeie arquivos fora do escopo, não atualize dependências e não edite `pom.xml` nem `ci.yml` sem pedido.
- Indentação de 4 espaços, como no código existente. Não reformate arquivos para agradar o Checkstyle.
- Branch a partir da `main`: `feature/<nº-da-issue>-<slug>`, ou `epic/<slug>` para um grupo de issues. Nunca commite na `main`.
- Commits em Conventional Commits, em português, citando a issue: `refactor: centraliza criação de Pedido com static factory (refs #28)`. Tipos em uso: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `ci`.
- PR para a `main`, ligado à issue, com CI verde. O merge é do mantenedor.
- Se a issue também exigir PR na loja, use `Closes #<nº>` só no PR que completa a issue (normalmente o último dos dois); o(s) PR(s) anterior(es) usam `Refs #<nº>` e citam o PR irmão com a referência completa `gajonuco/pecasbr-loja#<nº-do-PR>`, para rastreabilidade entre os repositórios.
- Só execute `git commit` e `git push`, ou crie e edite issues e PRs, quando eu pedir, e mostre antes o que será feito.

## Definição de pronto
`./mvnw -B test` passa; nenhum segredo, `System.out` ou `printStackTrace` novo; testes adicionados; README e ADR (`docs/adr/template.md`) atualizados quando arquitetura, segurança ou contrato da API mudarem. No fim, resuma: o que mudou, quais testes rodou e o resultado, riscos e o que ficou de fora.
