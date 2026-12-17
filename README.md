# Enterprise Workflow Engine

> Plataforma para modelagem, execução e auditoria de workflows corporativos — API REST e console web.

[![CI](https://github.com/PabloHoDev/enterprise-workflow-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/PabloHoDev/enterprise-workflow-engine/actions/workflows/ci.yml)
[![CodeQL](https://github.com/PabloHoDev/enterprise-workflow-engine/actions/workflows/codeql.yml/badge.svg)](https://github.com/PabloHoDev/enterprise-workflow-engine/actions/workflows/codeql.yml)
![Java 25](https://img.shields.io/badge/Java-25-informational)
![Spring Boot 4.2](https://img.shields.io/badge/Spring%20Boot-4.2-informational)
![PostgreSQL 18](https://img.shields.io/badge/PostgreSQL-18-informational)
![React 19](https://img.shields.io/badge/React-19-informational)
![TypeScript 6](https://img.shields.io/badge/TypeScript-6-informational)
![Vite 8](https://img.shields.io/badge/Vite-8-informational)
![Tailwind CSS 4](https://img.shields.io/badge/Tailwind%20CSS-4-informational)

## Visão geral

O **Enterprise Workflow Engine** é um motor de workflow: transforma processos de negócio — aprovações,
solicitações, validações — em fluxos executáveis, versionados e auditáveis, operados por um console web
ou integrados por uma API REST.

É um projeto **fullstack**: o backend em Java 25 com Spring Boot e PostgreSQL, e o console em React 19 com
TypeScript, servido pela própria aplicação na mesma origem.

Você descreve o processo (estados, transições, quem pode agir e sob quais condições) e o motor garante que
cada execução siga exatamente o que foi definido, registrando tudo o que acontece.

```text
REQUESTED ──submit──► PENDING_APPROVAL ──approve (MANAGER, amount ≤ 10000)──────────► APPROVED
                              │                                                          ▲
                              ├──send-to-finance (MANAGER, amount > 10000)──► FINANCIAL_VALIDATION
                              │                                                │         │
                              └──reject (MANAGER)──► REJECTED ◄──reject (FINANCE)        └─approve (FINANCE)
```

![Workflow concluído: diagrama do processo com o estado atual e histórico completo](docs/images/console-workflow.png)

---

## O que o motor faz

| Capacidade                  | Descrição                                                                                      |
| --------------------------- | ---------------------------------------------------------------------------------------------- |
| **Definições versionadas**  | Cada alteração de processo é uma nova versão; execuções em andamento não mudam de versão       |
| **Validação estrutural**    | Recusa processos sem estado inicial, com estados inalcançáveis, becos sem saída ou ações ambíguas |
| **Execução controlada**     | Só acontecem transições previstas a partir do estado atual                                     |
| **Regras declarativas**     | Transições condicionadas a dados da execução (`amount > 10000`)                                |
| **Autorização por papel**   | Por endpoint e por transição                                                                   |
| **Histórico**               | O que aconteceu com cada workflow, em ordem cronológica                                        |
| **Auditoria**               | Quem fez o quê, quando e com qual resultado — inclusive tentativas recusadas                   |
| **Consistência**            | Uma transação por operação e controle de concorrência otimista                                 |
| **Console web**             | Modelar, ativar, solicitar, decidir, acompanhar e auditar pelo navegador; tema claro/escuro, celular, WCAG 2 AA |
| **Segurança**               | Sessão HttpOnly + CSRF, BCrypt, bloqueio por tentativas, revogação imediata, CSP, auditoria de acesso |

---

## Como executar

**Para desenvolver** (JDK 25+ e Node 22+; **não precisa de Docker**):

```bash
./mvnw spring-boot:test-run                  # PostgreSQL embutido (:5433) + API em :8080, perfil local
cd frontend && npm install && npm run dev    # console em :5173, com proxy para a API
```

Abra **http://localhost:5173** e entre com uma das contas abaixo. O PostgreSQL embutido é baixado do Maven
Central e roda dentro da JVM. Os dados ficam em `.local/postgres` e persistem entre execuções; apague a
pasta para recomeçar do zero. Para usar outra porta, defina `LOCAL_DB_PORT`. Para usar um PostgreSQL
existente, defina `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` (usuário da aplicação) e, se as migrations usarem
outro usuário, `DB_MIGRATION_USERNAME` e `DB_MIGRATION_PASSWORD`. No Windows (cmd ou PowerShell), use
`mvnw.cmd`.

**Tudo em containers** (opcional, com Docker):

```bash
docker compose --profile app up --build      # http://localhost:8080
```

| Recurso      | Endereço                                |
| ------------ | --------------------------------------- |
| Console web  | http://localhost:8080 (ou :5173 em desenvolvimento) |
| Swagger UI   | http://localhost:8080/swagger-ui.html   |
| Health check | http://localhost:8080/actuator/health   |

### Contas de demonstração (perfil `local`)

Todas com a senha **`workflow-demo-2026`**:

| Usuário   | Quem é                | Papéis            |
| --------- | --------------------- | ----------------- |
| `admin`   | Ana Administradora    | `ADMIN`, `USER`   |
| `manager` | Marcos Gestor         | `USER`, `MANAGER` |
| `finance` | Fernanda Financeiro   | `USER`, `FINANCE` |
| `user`    | Lucas Solicitante     | `USER`            |

Contas apenas para desenvolvimento. Em produção, o primeiro administrador vem do ambiente e os demais são
criados pelo console ([SECURITY.md](docs/architecture/SECURITY.md)).

---

## Console web

| | |
| --- | --- |
| ![Painel](docs/images/console-dashboard.png) | ![Definição com versões e diagrama](docs/images/console-definition.png) |
| ![Regra de negócio recusando a aprovação](docs/images/console-rule-refused.png) | ![Celular, tema escuro](docs/images/console-mobile-dark.png) |

Pelo console, o roteiro de demonstração é:

1. **admin** → Definições → *Nova definição* → *Usar exemplo* → criar e **Ativar**;
2. **user** → *Nova solicitação* com `amount = 15000` → *Iniciar* → `submit`;
3. **manager** → `approve` é **recusado pela regra** (`amount ≤ 10000`) → `send-to-finance`;
4. **finance** → `approve` → workflow **Concluído**, com o histórico completo;
5. **admin** → Auditoria: todas as operações, inclusive a tentativa recusada.

---

## Exemplo pela API

Integrações usam HTTP Basic (sem sessão nem CSRF):

```bash
API=http://localhost:8080/api/v1
PASS=workflow-demo-2026

# 1. O administrador define o processo (a versão 1 nasce como rascunho)
curl -u admin:$PASS -X POST $API/workflow-definitions -H "Content-Type: application/json" -d '{
  "key": "purchase-approval",
  "name": "Purchase Approval",
  "states": [
    {"name": "REQUESTED", "type": "INITIAL"},
    {"name": "PENDING_APPROVAL", "type": "INTERMEDIATE"},
    {"name": "FINANCIAL_VALIDATION", "type": "INTERMEDIATE"},
    {"name": "APPROVED", "type": "TERMINAL"},
    {"name": "REJECTED", "type": "TERMINAL"}
  ],
  "transitions": [
    {"action": "submit", "from": "REQUESTED", "to": "PENDING_APPROVAL"},
    {"action": "approve", "from": "PENDING_APPROVAL", "to": "APPROVED", "requiredRole": "MANAGER",
     "rules": [{"field": "amount", "operator": "LESS_THAN_OR_EQUAL", "value": "10000"}]},
    {"action": "send-to-finance", "from": "PENDING_APPROVAL", "to": "FINANCIAL_VALIDATION", "requiredRole": "MANAGER",
     "rules": [{"field": "amount", "operator": "GREATER_THAN", "value": "10000"}]},
    {"action": "reject", "from": "PENDING_APPROVAL", "to": "REJECTED", "requiredRole": "MANAGER"},
    {"action": "approve", "from": "FINANCIAL_VALIDATION", "to": "APPROVED", "requiredRole": "FINANCE"},
    {"action": "reject", "from": "FINANCIAL_VALIDATION", "to": "REJECTED", "requiredRole": "FINANCE"}
  ]
}'

# 2. ...e a disponibiliza para execução
curl -u admin:$PASS -X POST $API/workflow-definitions/purchase-approval/versions/1/activate

# 3. Um usuário cria e inicia uma solicitação de 15.000 (guarde o "id" da resposta)
curl -u user:$PASS -X POST $API/workflows -H "Content-Type: application/json" \
  -d '{"definitionKey": "purchase-approval", "variables": {"amount": 15000}}'
ID=<id retornado>
curl -u user:$PASS -X POST $API/workflows/$ID/start
curl -u user:$PASS -X POST $API/workflows/$ID/actions -H "Content-Type: application/json" -d '{"action": "submit"}'

# 4. O gestor tenta aprovar direto: recusado (422), a regra exige amount <= 10000
curl -u manager:$PASS -X POST $API/workflows/$ID/actions -H "Content-Type: application/json" -d '{"action": "approve"}'

# 5. O gestor encaminha ao financeiro, que aprova
curl -u manager:$PASS -X POST $API/workflows/$ID/actions -H "Content-Type: application/json" -d '{"action": "send-to-finance"}'
curl -u finance:$PASS -X POST $API/workflows/$ID/actions -H "Content-Type: application/json" -d '{"action": "approve"}'

# 6. O que aconteceu, e quem fez o quê (incluindo a tentativa recusada)
curl -u user:$PASS $API/workflows/$ID/history
curl -u admin:$PASS "$API/audit-records?resourceId=$ID"
```

Referência completa da API: [API_DESIGN.md](docs/architecture/API_DESIGN.md).

---

## Arquitetura

**Modular Monolith + Clean Architecture**: uma única aplicação, organizada em módulos de negócio com
limites explícitos, cada um com suas camadas.

```text
com.pablohenrique.workflowengine
├── definition/      Workflow Definition — como o processo funciona
├── execution/       Workflow Execution  — o que acontece em cada execução
├── rules/           Rules               — esta operação pode ser realizada?
├── audit/           Audit               — quem fez o quê, quando e com qual resultado
├── identity/        Identity            — quem é o Actor e quais papéis tem
└── infrastructure/  segurança HTTP, erros, limites, hospedagem do console, OpenAPI

frontend/            Console web (React + TypeScript), servido pela aplicação na mesma origem

Dentro de cada módulo:
contract/  →  domain/  →  application/  →  infrastructure/  +  interfaces/rest/
```

- O **domínio é Java puro**: não conhece Spring, JPA nem HTTP, e é testado sem infraestrutura.
- Módulos só se comunicam por **contratos públicos** (`contract`).
- Esses limites são **verificados a cada build** por testes de arquitetura (ArchUnit).

### Console web

SPA em React 19 + TypeScript, compilada pelo Vite e empacotada no JAR: em produção, a API e o console
saem do mesmo endereço, sem CORS (ADR-008).

```text
frontend/src
├── api/          cliente HTTP tipado (envia o token CSRF, traduz Problem Details em erros)
├── auth/         sessão do usuário e rotas protegidas por papel
├── features/     uma pasta por tela: dashboard, workflows, definitions, audit, users, profile, auth
├── components/   componentes visuais reutilizáveis
└── lib/          funções puras (variáveis, formatação), testadas isoladamente
```

- Os dados do servidor ficam no **TanStack Query** (cache, recarga e estado de carregamento). A URL guarda
  os filtros, então uma lista filtrada pode ser compartilhada.
- A autenticação é por **sessão em cookie HttpOnly + CSRF**: o JavaScript nunca toca na senha nem num token.
- O console só **esconde** o que o papel não permite. Quem **decide** é sempre a API, que confere tudo de novo.
- Acessibilidade WCAG 2 AA verificada pelo axe nos testes de navegador, com tema claro/escuro e layout para
  celular.

Detalhes: [ARCHITECTURE.md](docs/architecture/ARCHITECTURE.md) ·
[MODULES.md](docs/architecture/MODULES.md) · [decisões em vigor](docs/architecture/DECISIONS.md) ·
[ADRs](docs/adr/README.md)

---

## Stack

| Camada | Em uso | Planejado |
| --- | --- | --- |
| **Linguagem** | Java 25 no backend; TypeScript 6 em modo estrito no console | |
| **Backend** | Spring Boot 4.2 (Web MVC, Data JPA, Security, Session JDBC, Actuator); Modular Monolith com limites verificados por ArchUnit | Eventos de domínio com padrão outbox ([#62](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/62)) |
| **API** | REST versionada, OpenAPI (springdoc) e Swagger UI, erros em Problem Details (RFC 9457) | |
| **Banco** | PostgreSQL 18 com migrations Flyway; PostgreSQL embutido no desenvolvimento e nos testes, sem Docker | Usuários separados para migração e aplicação ([#110](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/110)) |
| **Console web** | React 19, React Router 8, TanStack Query 5, Tailwind CSS 4, ícones Lucide; build com Vite 8, servido pela própria aplicação | |
| **Autenticação** | Sessão em cookie HttpOnly + CSRF no console; HTTP Basic nas integrações; senhas com BCrypt e bloqueio por tentativas | Login por OIDC com MFA e SSO ([#71](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/71)) |
| **Testes** | Backend: JUnit, AssertJ, MockMvc, Testcontainers, ArchUnit, JaCoCo (mínimo de 80%). Console: Vitest, Testing Library, Playwright em navegador real, axe (WCAG 2 AA) | |
| **Qualidade** | ESLint, GitHub Actions com 8 verificações obrigatórias, CodeQL, Gitleaks, Dependabot | Formatação automática com Spotless e Prettier ([#56](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/56)) |
| **Observabilidade** | Actuator (health e métricas restritas a `ADMIN`), id de requisição nos logs | Exportação de métricas (Prometheus/OTLP) e tracing ([#63](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/63)) |
| **Entrega** | Imagem Docker construída na CI, Docker Compose para rodar tudo localmente | Publicação em registry e deploy automatizado ([#67](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/67)) |

---

## Testes

```bash
./mvnw verify
```

Executa testes unitários de domínio, testes de arquitetura e testes de integração (API, segurança e
PostgreSQL reais), e gera o relatório de cobertura em `target/site/jacoco/index.html`.

Os testes de integração rodam sempre, sem nenhuma instalação. Se houver Docker, usam um container via
Testcontainers; senão, usam um PostgreSQL 18 embutido. A CI usa sempre o embutido, para não depender do
limite de downloads do Docker Hub. Para forçar o embutido mesmo com
Docker, defina `EWE_TEST_DB=embedded`. Para usar um banco existente e descartável, defina `EWE_TEST_DB_URL`,
`EWE_TEST_DB_USERNAME` e `EWE_TEST_DB_PASSWORD`.

Console:

```bash
cd frontend
npm run lint && npm run typecheck && npm test    # estáticos e unitários
npm run e2e                                      # navegador real contra a aplicação (ver TEST_STRATEGY)
```

Detalhes: [TEST_STRATEGY.md](docs/quality/TEST_STRATEGY.md).

---

## Documentação

| Área         | Documentos                                                                                              |
| ------------ | ------------------------------------------------------------------------------------------------------- |
| Produto      | [Visão](docs/product/VISION.md) · [Domínio](docs/product/DOMAIN.md) · [Requisitos](docs/product/REQUIREMENTS.md) · [Casos de uso](docs/product/USE_CASES.md) · [Regras de negócio](docs/product/BUSINESS_RULES.md) |
| Arquitetura  | [Arquitetura](docs/architecture/ARCHITECTURE.md) · [Módulos](docs/architecture/MODULES.md) · [Modelo de dados](docs/architecture/DATA_MODEL.md) · [API](docs/architecture/API_DESIGN.md) · [Segurança](docs/architecture/SECURITY.md) · [Deployment](docs/architecture/DEPLOYMENT.md) |
| Decisões     | [ADRs](docs/adr/README.md) · [Decisões em vigor](docs/architecture/DECISIONS.md) · [Log de decisões](docs/quality/DECISION_LOG.md) |
| Qualidade    | [Estratégia de testes](docs/quality/TEST_STRATEGY.md) · [Padrões de código](docs/quality/CODE_STANDARDS.md) · [Definition of Done](docs/quality/DEFINITION_OF_DONE.md) · [Checklists](docs/quality/CHECKLISTS.md) |
| Evolução     | [Como o projeto evoluiu](docs/EVOLUCAO.md) · [Roadmap](docs/product/ROADMAP.md) · [Backlog técnico](docs/product/TECHNICAL_BACKLOG.md) · [Dívida técnica](docs/releases/TECHNICAL_DEBT.md) · [Changelog](docs/releases/CHANGELOG.md) · [Versionamento](docs/releases/VERSIONING.md) |
| Governança   | [Project Governance](docs/PROJECT_GOVERNANCE.md) · [Como contribuir](CONTRIBUTING.md) · [Política de segurança](SECURITY.md) |

Índice completo: [docs/README.md](docs/README.md).

---

## Status do projeto

**Em desenvolvimento.** A versão `0.1.0` está implementada e testada na CI; falta a validação final e a
publicação ([#58](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/58)).

| Milestone                       | Status                         |
| ------------------------------- | ------------------------------ |
| 0 — Foundation                  | Concluído                      |
| 1 — Product Definition          | Concluído                      |
| 2 — Architecture Foundation     | Implementado, em validação     |
| 3 — Workflow Engine Core        | Implementado, em validação     |
| 4 — Enterprise Features         | Parcial                        |
| 5 — Production Ready            | Parcial                        |

Próximos passos: login por OIDC com MFA e SSO, transições automáticas, eventos de domínio e operação
(métricas, tracing, deployment). O planejamento está no [Roadmap](docs/product/ROADMAP.md) e nas
[issues](https://github.com/PabloHoDev/enterprise-workflow-engine/issues).

---

## Como este projeto evoluiu

Este repositório não nasceu profissional, e o histórico do Git mostra isso. Entre agosto e outubro de 2026,
o produto inteiro foi construído direto na `main`: 434 commits, a maioria com mensagens como
`Update README.md`, sem Pull Request, sem revisão e sem a CI como portão.

Em dezembro de 2026 começou a profissionalização: `main` protegida, tudo por PR com CI obrigatória,
Conventional Commits, Dependabot, CodeQL e uma auditoria de segurança do código inteiro. Ela encontrou, entre
outros, um jeito de contornar uma regra de negócio pela API, que agora é teste automatizado.

O histórico antigo não foi reescrito, porque ele é o ponto de partida. A história completa, com os
incidentes reais (causa, correção e o que mudou) e os riscos que ainda estão abertos, está em
[Como este projeto evoluiu](docs/EVOLUCAO.md).

---

## Objetivo do projeto

Demonstrar, em um sistema completo, práticas de engenharia backend usadas em ambientes corporativos:
arquitetura modular, Domain-Driven Design, Clean Architecture, APIs REST, persistência, segurança, testes
automatizados, containers e CI, com decisões registradas e justificadas.

O projeto é construído de forma incremental: cada etapa é planejada, implementada, validada e documentada
antes da seguinte, conforme o [modelo de governança](docs/PROJECT_GOVERNANCE.md). Todo trabalho entra por
Pull Request com CI verde e revisão ([CONTRIBUTING.md](CONTRIBUTING.md)).

---

## Licença

Distribuído sob a licença [MIT](LICENSE).
