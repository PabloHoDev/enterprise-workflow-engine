# CLAUDE.md — Enterprise Workflow Engine

Instruções para agentes de IA (e um resumo útil para pessoas) que trabalham neste repositório.
O fluxo completo está no [CONTRIBUTING.md](CONTRIBUTING.md); aqui fica o essencial.

## O projeto

Motor de workflow: definições de processo versionadas (States, Transitions, Rules, papéis), execução
controlada, histórico e auditoria. Uma API REST (Spring Boot) e um console web (React) servido pela
própria aplicação, na mesma origem. Projeto de portfólio: o processo é tão visível quanto o código.

## Comandos

```bash
./mvnw spring-boot:test-run      # PostgreSQL embutido + API :8080 (perfil local), sem Docker
./mvnw spotless:apply           # formata o Java (o verify falha se estiver fora do padrão)
./mvnw verify                    # formatação, testes unitários, arquitetura, integração e JaCoCo
cd frontend && npm run dev       # console :5173 com proxy para a API
npm run format                   # formata o console (Prettier)
npm run format:check && npm run lint && npm run typecheck && npm test && npm run build
npm run e2e                      # Playwright contra a aplicação real
```

No Windows: `mvnw.cmd`. Contas de demonstração (perfil `local`): `admin`, `manager`, `finance`, `user`,
com a senha de desenvolvimento do README.

## Arquitetura

Modular Monolith + Clean Architecture (ADR-001, ADR-002). Pacote raiz `com.pablohenrique.workflowengine`:

- módulos `definition`, `execution`, `rules`, `audit`, `identity`; `infrastructure` para o transversal;
- dentro de cada módulo: `contract/` → `domain/` → `application/` → `infrastructure/` + `interfaces/rest/`.

Regras verificadas pelo `ArchitectureTest` a cada build:

- `domain` e `contract` são Java puro: nada de Spring, Jakarta, Hibernate, Jackson ou Swagger;
- um módulo só usa outro pelo pacote `contract`; não há ciclo entre módulos;
- transação por caso de uso, na camada `application`; lock otimista por aggregate (`409` em conflito);
- erros da API em Problem Details (RFC 9457): `409` conflito de estado, `422` recusa por regra.

Migrations Flyway em `src/main/resources/db/migration`: nunca edite uma migration já publicada, crie a
próxima `V{n}__descricao.sql`.

## Regras do repositório

- Nunca commitar na `main`. Branch `tipo/descricao-curta` a partir da `main` atualizada.
- Commits em Conventional Commits, em português, no imperativo, agrupados por assunto.
- Tudo entra por PR com o template preenchido, `Closes #N`, CI verde e *Squash and merge*.
- Pode sem perguntar: criar branch, commitar nela, rodar checks, push da branch e abrir PR.
- Pede aprovação: merge na `main`, reescrita de histórico, apagar branches remotas, configuração do
  repositório, deploy e qualquer coisa em banco de produção.
- Regra de negócio tem teste; bug corrigido ganha teste que o reproduz.
- Decisão estrutural → ADR (`docs/adr/`); decisão menor → `docs/quality/DECISION_LOG.md`;
  mudança visível → `docs/releases/CHANGELOG.md` em `[Não lançado]`.
- Segredos nunca em código, chat, prints ou logs. `.env.example` sem valores reais.
- Não anunciar no README ou nos topics do GitHub tecnologia que o projeto não usa.

## Onde está cada coisa

| Assunto            | Documento                                    |
| ------------------ | -------------------------------------------- |
| Domínio e regras   | `docs/product/DOMAIN.md`, `BUSINESS_RULES.md` |
| Requisitos e casos de uso | `docs/product/REQUIREMENTS.md`, `USE_CASES.md` |
| Arquitetura        | `docs/architecture/ARCHITECTURE.md`, `MODULES.md` |
| API                | `docs/architecture/API_DESIGN.md`            |
| Segurança          | `docs/architecture/SECURITY.md`              |
| Testes             | `docs/quality/TEST_STRATEGY.md`              |
| Planejamento       | GitHub Issues e `docs/product/ROADMAP.md`    |
