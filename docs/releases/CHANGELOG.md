# Changelog

Mudanças relevantes do **Enterprise Workflow Engine**, por versão.

O formato segue [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o versionamento segue
`docs/releases/VERSIONING.md`.

---

## [Não lançado]

Nada ainda.

---

## [0.1.0] — 2026-12-25

Primeira versão publicada: modelar um processo de aprovação, executá-lo de ponta a ponta pela API ou pelo
console e auditar tudo o que aconteceu. Notas para quem usa a aplicação: `docs/releases/RELEASE_NOTES.md`.

### Release — 2026-12-25

- Validação final: Milestones 2 e 3 aprovados; validação visual do console com capturas geradas pela CI a
  partir do roteiro E2E (#152), que encontrou o diagrama cortado (#153, corrigido abaixo). As imagens do README
  foram refeitas a partir dessas capturas, e o painel deu lugar à trilha de auditoria.

### Corrigido — 2026-12-25 (console)

- O diagrama do fluxo aparecia cortado, sem sinal de que havia mais para o lado (#153). Na página do Workflow,
  ele passa a ocupar a largura inteira, e no desktop o processo de exemplo cabe sem rolar. Quando não cabe, a
  borda ganha um degradê e a tela avisa que dá para rolar.

### Documentação — 2026-12-25

- O CONTRIBUTING orienta usar o JDK 25 também localmente, o mesmo da CI; a validação local no JDK 25 foi
  feita, e a TD-007 está resolvida (#76).

### Segurança — 2026-12-25

- Errar a senha de alguém de propósito não bloqueia mais a conta dessa pessoa (#136, BR-047, DL-037). Cinco
  senhas erradas vindas de um IP impedem só esse IP de tentar a conta (`429` com `Retry-After`), no console e
  no HTTP Basic; de outro IP, o login segue normal. A conta inteira passa a bloquear com 20 falhas consecutivas,
  em vez de 5. Nova propriedade: `workflow-engine.identity.lockout.max-failed-attempts-per-origin` (padrão 5).

### Corrigido — 2026-12-24

- As Rules passam a comparar pelo tipo JSON da variável (BR-053, DL-035). Antes, um texto que parecia número
  era convertido: `"007"` satisfazia `EQUALS 7` e `"00123"` não satisfazia `NOT_EQUALS 123`, o que aprovava ou
  bloqueava Transitions sobre códigos, CEPs e matrículas. Agora texto compara como texto exato e só número JSON
  compara como número. **Mudança de comportamento:** quem envia valores numéricos como texto pela API (por
  exemplo, `"amount": "15000"`) precisa enviá-los como números; senão as Rules de ordem ficam não satisfeitas.
  O console também deixou de converter em número o valor com zero à esquerda (#137).

### Segurança — 2026-12-17

- A cadeia de segurança passa a negar por padrão (#111). Antes, qualquer caminho fora de `/api/**` era
  público; agora só as rotas do console, `/assets/**` e o ícone são, e o resto recebe `401` ou `403`. O
  console passa a codificar todo valor que põe no caminho das chamadas à API, inclusive o id do Workflow
  vindo da URL da página.
- A política de senha passa a recusar senhas comuns e vazadas, a partir de uma lista local (NIST SP 800-63B).
  As contas iniciais da configuração só aceitam senha em texto ou `{bcrypt}`: `{noop}` grava a senha em texto
  puro e agora só é aceito no perfil de testes; com ele em outro perfil, a aplicação não sobe (DL-034, #111).
- Endurecimentos da infraestrutura local e da CI (#111). O `docker-compose.yml` publica o PostgreSQL e a
  aplicação só em `127.0.0.1`; antes, o banco ficava acessível na rede com a senha padrão. As imagens base do
  Dockerfile e do compose passam a ser fixadas pelo digest, e a imagem ganha `HEALTHCHECK` na sonda de
  liveness, conferido pela CI ao subir a imagem. O `npm audit` da CI passa a incluir as dependências de
  desenvolvimento, que rodam na CI e na máquina de quem desenvolve.
- O banco passa a proteger o History e a auditoria (DL-033). As migrations rodam com o dono do schema
  (`DB_MIGRATION_USERNAME`/`DB_MIGRATION_PASSWORD`), e a aplicação conecta com um usuário que só lê e grava
  dados, sem `UPDATE` nem `DELETE` nessas duas tabelas. Triggers (`V8`) recusam alteração e exclusão nelas
  para qualquer usuário. Antes, uma falha ou injeção com a credencial da aplicação podia alterar o schema ou
  apagar rastros (#110). O compose, o banco embutido e a CI passam a usar os dois usuários; um volume local
  do compose anterior a isso precisa ser recriado (`docker compose down -v`).
- O limite de falhas por origem passa a valer também para HTTP Basic, com o mesmo contador do login do
  console (DL-032). Antes, qualquer pessoa podia testar senhas via Basic sem limite por origem e bloquear
  qualquer conta, inclusive a do administrador. Atingido o limite, a origem recebe `429` com `Retry-After`
  antes de a senha ser conferida (#109).
- Cada usuário passa a ver só os Workflows que criou, os dos processos em que atua por papel e, se for
  administrador, todos (ADR-011, BR-052). Antes, qualquer usuário autenticado lia os Workflows, as variáveis
  e o History de todos. O filtro fica na consulta, e um Workflow fora do escopo responde `404` (#108).
  Listagem, resumo e painel do console mostram só os Workflows visíveis. Migration `V7` cria os índices do
  filtro.
- Iniciar e cancelar um Workflow passam a exigir autorização (ADR-010, BR-036, BR-051): só quem o criou ou um
  administrador. Antes, qualquer usuário autenticado cancelava o Workflow de outra pessoa. Os demais
  recebem `403`, e a recusa fica na auditoria (#107).
- A API passa a informar o dono do Workflow (`createdBy`), e o console mostra "Criado por" e esconde Iniciar
  e Cancelar de quem não pode usá-los. Migration `V6` preenche o dono dos Workflows existentes a partir do
  History.

### Segurança — 2026-12-16

- Uma ação não altera mais variáveis que o Workflow já tem (BR-050). Antes, quem executava a ação podia
  reenviar o `amount` com outro valor e aprovar uma compra acima do limite da Rule. Agora a ação é recusada
  com `422 Variable change not allowed`, e as variáveis acrescentadas ficam registradas na auditoria (#106).

### Adicionado — 2026-10-03

**Ambiente sem Docker**

- PostgreSQL 18 embutido (`io.zonky.test:embedded-postgres`) para os testes de integração quando não há
  Docker. A suíte completa roda em qualquer máquina, e nenhum teste é mais ignorado por falta de banco.
- `./mvnw spring-boot:test-run` sobe o PostgreSQL embutido, com dados persistentes em `.local/postgres`, e a
  aplicação com o perfil `local`. O Docker Compose passa a ser opcional.

**Console web** (ADR-008)

- SPA em React 19 + TypeScript, servida pela própria aplicação na mesma origem da API.
- Painel com contagem por status e execuções recentes.
- Workflows: lista com filtros na URL, criação com variáveis, detalhe com ações disponíveis, regras de cada
  transição, diagrama do processo com o estado atual, histórico e cancelamento.
- Definições: lista, detalhe com versões e diagrama, ativação/desativação, editor de definição e de nova
  versão com pré-visualização e exemplo pronto.
- Auditoria com filtros; gestão de usuários; perfil com troca de senha.
- Tema claro/escuro, layout responsivo e verificação automática de acessibilidade (WCAG 2 AA).

**Identidade e segurança** (ADR-007)

- Módulo Identity: contas no PostgreSQL com BCrypt, política de senha, bloqueio após 5 falhas, gestão
  pelo administrador, troca da própria senha e proteção do último administrador.
- Login do console por sessão em cookie HttpOnly guardada no PostgreSQL, com CSRF e rotação a cada login.
- Revogação imediata: mudança de acesso encerra as sessões do usuário.
- Limite de falhas de login por IP (`429`), limite de 256 KB por requisição (`413`).
- Cabeçalhos CSP, Referrer-Policy e Permissions-Policy.
- Auditoria de login, falha de login, bloqueio, logout, acesso negado e gestão de contas.
- `GET /api/v1/workflows/summary` e `activeVersion` na listagem de definições.

**Engenharia**

- Testes unitários do console (Vitest), testes end-to-end com Playwright e axe, testes de identidade e
  segurança no backend.
- CI com jobs de console e end-to-end; CodeQL; Dependabot.
- ADR-007 e ADR-008.

### Alterado — 2026-10-03

- ADR-005 (HTTP Basic com usuários na configuração) substituído pelo ADR-007. HTTP Basic continua
  disponível para integrações, com as contas do banco.
- `workflow-engine.security.users` substituído por `workflow-engine.identity.seed-users`.
- `Dockerfile` ganhou um estágio Node para o build do console.

### Adicionado — 2026-10-02

**Workflow Definition**

- Criação de Workflow Definitions com States, Transitions, papéis exigidos e Rules.
- Versionamento: novas versões não alteram as anteriores; estrutura imutável após a criação.
- Ativação e desativação de versões, com no máximo uma versão ativa por definição.
- Validação estrutural: State inicial único, State terminal obrigatório, States alcançáveis, sem becos
  sem saída e sem ações ambíguas.

**Workflow Execution**

- Criação de Workflows a partir da versão ativa, presos a ela durante toda a execução.
- Início, execução de ações, cancelamento e encerramento em States terminais.
- Autorização por papel em cada Transition.
- History cronológico de toda mudança relevante.
- Consulta de Workflows com filtros e das ações disponíveis no State atual.
- Controle de concorrência otimista: operações conflitantes retornam `409`.

**Rules**

- Rules declarativas por Transition, com os operadores `EQUALS`, `NOT_EQUALS`, `GREATER_THAN`,
  `GREATER_THAN_OR_EQUAL`, `LESS_THAN`, `LESS_THAN_OR_EQUAL` e `EXISTS`.
- Avaliação determinística sobre as variáveis do Workflow, com suporte a campos aninhados.

**Audit**

- Registro das operações sobre definições e Workflows, com Actor, recurso, momento e resultado.
- Registro de operações recusadas pelo domínio.
- Consulta de auditoria com filtros, restrita a administradores.

**Plataforma**

- API REST versionada (`/api/v1`) com documentação OpenAPI e Swagger UI.
- Erros no formato Problem Details (RFC 9457).
- Autenticação HTTP Basic stateless, com usuários definidos por configuração externa.
- Perfis `local`, `test` e `prod`; configuração por variáveis de ambiente.
- Migrations Flyway para PostgreSQL.
- Health checks (liveness e readiness), métricas e correlação de requisições por `X-Request-Id`.
- Logs estruturados no perfil `prod`.
- `Dockerfile` multi-stage, `docker-compose.yml` para ambiente local e pipeline de CI no GitHub Actions.

**Qualidade**

- Testes unitários de domínio, testes de arquitetura (ArchUnit) e testes de integração com PostgreSQL.
- Relatório de cobertura (JaCoCo) e quality gate de 80% de linhas em CI.

**Documentação**

- ADR-002 a ADR-006.
- Documentos de API, segurança, decisões, estratégia de testes, padrões de código, Definition of Done,
  checklists, versionamento, dívida técnica e backlog técnico.

### Alterado

- Java alvo de 21 para 25.
- `spring-boot-starter-web` substituído por `spring-boot-starter-webmvc`.
- ADRs renomeados para `ADR-NNN.md`; `PROJECT_GOVERNANCE.md` movido para `docs/`.
- `ROADMAP.md`: status dos milestones corrigidos para refletir o estado real.
- `DEPLOYMENT.md`, `DATA_MODEL.md`, `VISION.md` e `ADR-000.md`: conteúdo truncado completado.
- `BUSINESS_RULES.md`: acrescentadas BR-041 a BR-045.

### Corrigido

- Maven Wrapper: `mvnw` e `mvnw.cmd` estavam vazios.
- `.gitignore` estava vazio e um arquivo de `target/` estava versionado.

---

## Histórico anterior

Antes desta versão, o repositório continha apenas a documentação de produto e de arquitetura e o esqueleto
da aplicação Spring Boot. A evolução desse período está em `docs/product/ROADMAP.md`.
