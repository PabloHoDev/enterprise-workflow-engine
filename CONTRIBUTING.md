# Como contribuir

Este documento descreve o fluxo de trabalho do **Enterprise Workflow Engine**: do planejamento ao merge.
O projeto segue o processo de uma equipe de software: tudo entra na `main` por Pull Request, com CI verde
e revisão.

## Sumário

- [Ambiente](#ambiente)
- [Planejamento](#planejamento)
- [Branches](#branches)
- [Commits](#commits)
- [Pull Requests](#pull-requests)
- [Checks locais](#checks-locais)
- [Decisões e documentação](#decisões-e-documentação)
- [Releases](#releases)
- [Segurança](#segurança)

## Ambiente

| Ferramenta | Versão                                   |
| ---------- | ---------------------------------------- |
| JDK        | 25 (a CI usa Temurin 25)                 |
| Node.js    | 24 LTS (mínimo 22)                       |
| Docker     | opcional: Testcontainers e Compose       |

```bash
./mvnw spring-boot:test-run                  # PostgreSQL embutido + API em :8080 (perfil local)
cd frontend && npm install && npm run dev    # console em :5173, com proxy para a API
```

Use o JDK 25 também localmente, o mesmo da CI. Um JDK mais novo compila com `--release 25`, mas não reproduz
a CI: o formatador e as dependências rodam sobre o JDK da máquina. O Temurin 25 está em
[adoptium.net](https://adoptium.net/) (no Windows: `winget install EclipseAdoptium.Temurin.25.JDK`); com
vários JDKs, aponte o `JAVA_HOME` para o 25 antes de rodar o `./mvnw`. A validação local no JDK 25 foi feita
em 2026-12-24 (`./mvnw verify` completo, #76).

No Windows, use `mvnw.cmd`. Variáveis de ambiente opcionais estão em `.env.example`, sem valores reais.
O `.env` é ignorado pelo Git e nunca deve ser versionado.

## Planejamento

- Todo trabalho começa numa **issue**. Use os templates (bug, melhoria ou dívida técnica).
- O quadro do GitHub Projects acompanha o andamento: **Backlog → Em andamento → Em revisão → Feito**.
- Decisões grandes viram ADR antes da implementação (ver [Decisões e documentação](#decisões-e-documentação)).

## Branches

A `main` é sempre estável e pronta para deploy. **Ninguém commita direto na `main`.**

```bash
git switch main && git pull
git switch -c tipo/descricao-curta
```

| Prefixo      | Uso                                           |
| ------------ | --------------------------------------------- |
| `feat/`      | nova funcionalidade                           |
| `fix/`       | correção de bug                               |
| `refactor/`  | mudança interna sem alterar comportamento     |
| `test/`      | testes                                        |
| `docs/`      | documentação                                  |
| `chore/`     | manutenção, dependências, configuração        |
| `ci/`        | pipeline e automação                          |
| `perf/`      | desempenho                                    |
| `hotfix/`    | correção urgente em produção                  |

Uma branch trata de um assunto só. PRs pequenos são revisados mais rápido e com mais atenção.

## Commits

Mensagens em [Conventional Commits](https://www.conventionalcommits.org/pt-br/), em português e no
imperativo:

```text
feat(execution): recusa ação fora do estado atual
fix(identity): não revela se a conta existe no erro de login
docs(adr): registra a escolha do provedor de identidade
```

- Escopos usuais: `definition`, `execution`, `rules`, `audit`, `identity`, `web`, `console`, `ci`, `deps`.
- Commits agrupados por assunto: nunca um commit por arquivo, nunca "Update arquivo.java".
- Proibido: `--no-verify`, force-push na `main` e reescrita de histórico compartilhado. Force-push só na
  própria branch, com `--force-with-lease`.

## Pull Requests

1. Abra o PR para a `main` preenchendo o template, com `Closes #N` apontando para a issue.
2. A CI precisa estar verde: Gitleaks, backend (formatação, testes e cobertura mínima de 80%), console
   (formatação, lint, tipos, testes, build e auditoria de dependências), end-to-end, imagem Docker e CodeQL.
3. Revisão obrigatória antes do merge.
4. Merge sempre por **Squash and merge**, com título em Conventional Commits. A branch é apagada depois.

PRs do Dependabot seguem o mesmo critério: CI verde e leitura das notas de versão antes do merge, com
atenção a saltos de versão principal.

## Checks locais

Rode antes de abrir o PR:

```bash
./mvnw spotless:apply                                # formata o Java (Palantir Java Format)
./mvnw verify                                        # formatação, unitários, arquitetura, integração e cobertura

cd frontend
npm run format                                       # formata o console (Prettier)
npm run format:check && npm run lint && npm run typecheck && npm test   # console
npm run build
npm run e2e                                          # navegador real (docs/quality/TEST_STRATEGY.md)
```

A formatação não é discutida na revisão: o código segue o Palantir Java Format (Java) e o Prettier
(console), e a CI recusa o que estiver fora do padrão (DL-036). Configure o editor para formatar ao salvar.
Um commit só de formatação vai para o `.git-blame-ignore-revs`; para o `git blame` local ignorá-lo, rode uma
vez `git config blame.ignoreRevsFile .git-blame-ignore-revs` (o GitHub já lê o arquivo sozinho).

Regras de qualidade:

- Regra de negócio tem teste. Bug corrigido ganha um teste que o reproduz.
- O domínio é Java puro, e os limites entre módulos são verificados pelo `ArchitectureTest`.
- Validação de entrada e autorização sempre no servidor; o console não decide regra de negócio.

Detalhes em [CODE_STANDARDS.md](docs/quality/CODE_STANDARDS.md) e
[DEFINITION_OF_DONE.md](docs/quality/DEFINITION_OF_DONE.md).

## Decisões e documentação

| O quê                                       | Onde                                                        |
| ------------------------------------------- | ----------------------------------------------------------- |
| Decisão estrutural, difícil de reverter     | ADR em [`docs/adr/`](docs/adr/README.md)                    |
| Decisão menor, cujo motivo não está no código | [`DECISION_LOG.md`](docs/quality/DECISION_LOG.md)          |
| Mudança visível para quem usa               | [`CHANGELOG.md`](docs/releases/CHANGELOG.md), em `[Não lançado]` |
| Limitação conhecida                         | issue com o label `tech-debt`                               |

## Releases

- Versionamento semântico ([VERSIONING.md](docs/releases/VERSIONING.md)). Enquanto a versão for `0.x`,
  a API pode mudar de forma incompatível entre versões `MINOR`.
- Cada marco fechado vira uma tag `vX.Y.Z` e uma GitHub Release com as notas de versão.

## Segurança

- Segredos nunca entram em código, issues, PRs, prints ou logs. O Gitleaks verifica todo o histórico a
  cada PR. Um segredo exposto é tratado como vazado: revogue e gere outro.
- Vulnerabilidades são reportadas em particular, conforme o [SECURITY.md](SECURITY.md).
