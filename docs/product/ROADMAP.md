# Product Roadmap

# Enterprise Workflow Engine

**Versão:** 0.2
**Status:** Em desenvolvimento

---

# 1. Objetivo

Este documento apresenta a evolução planejada do **Enterprise Workflow Engine**: os marcos do produto, o
que já foi entregue e o que vem a seguir.

Legenda:

| Símbolo | Significado                                                     |
| ------- | --------------------------------------------------------------- |
| 🟢      | Concluído e aprovado                                            |
| 🟡      | Implementado, aguardando validação e aprovação (governança §6)  |
| 🔲      | Próximo                                                         |
| ⚪      | Planejado                                                       |

## Em uma tabela

| Etapa | Entrega                                        | Marco    | Status                      | Issues |
| ----- | ---------------------------------------------- | -------- | --------------------------- | ------ |
| 00    | Visão e definição do produto (Fases 01–07)     | `v0.1.0` | ✅ pronta                   |        |
| 01    | Núcleo do motor (Fases 08–13)                  | `v0.1.0` | ✅ pronta                   |        |
| 02    | Segurança e console (Fases 14–16)              | `v0.1.0` | ✅ pronta                   | #58    |
| —     | Profissionalização do repositório              | `v0.1.0` | 🔄 segurança concluída; segue nas Fases 2 a 5 | #97 |
| 03    | Release 0.1.0 (Fase 17)                        | `v0.1.0` | ✅ publicada                | #58    |
| 03    | OIDC, MFA e SSO (Fase 18)                      |          | ⏳ planejada                | #71    |
| 03    | Transições automáticas e eventos (Fase 19)     |          | ⏳ planejada                | #61, #62 |
| 03    | Operação: métricas, tracing e deploy (Fase 20) | `v1.0.0` | ⏳ planejada                | #63, #67 |

A mesma tabela, com o critério de pronto de cada etapa, abre o [README](../../README.md#roteiro). Os marcos
abaixo detalham o que cada um entrega.

---

# 2. Milestones

## Milestone 0 — Foundation

**Status:** 🟢 Concluído

Base inicial do projeto: estrutura, documentação base, modelo de governança.

---

## Milestone 1 — Product Definition

**Status:** 🟢 Concluído

Visão, domínio, requisitos, casos de uso e regras de negócio.

---

## Milestone 2 — Architecture Foundation

**Status:** 🟢 Concluído (aprovado na release `v0.1.0`)

Base arquitetural e técnica do sistema.

- 🟢 Arquitetura, módulos, modelo de dados e deployment documentados;
- 🟢 Stack, estrutura de pacotes, persistência e segurança decididas (ADR-002 a ADR-005);
- 🟢 Projeto Maven, perfis de ambiente, migrations, base de testes, Docker e CI.

---

## Milestone 3 — Workflow Engine Core

**Status:** 🟢 Concluído (aprovado na release `v0.1.0`)

Núcleo do motor de workflow.

- 🟢 Workflow Definitions versionadas, com validação estrutural (UC-001 a UC-005);
- 🟢 Execução: criação, início, ações, cancelamento e estados terminais (UC-006 a UC-009, UC-012);
- 🟢 Rules declarativas por Transition;
- 🟢 History da execução (UC-010);
- 🟢 API REST documentada (OpenAPI).

---

## Milestone 4 — Enterprise Features

**Status:** 🟡 Parcialmente implementado

Capacidades que aproximam o sistema de um cenário corporativo real.

- 🟢 Autenticação e autorização por papel, por endpoint e por Transition;
- 🟢 Identidade: contas no banco, política de senha, bloqueio, sessão segura, revogação (ADR-007);
- 🟢 Console web: definições, execuções, auditoria e usuários (ADR-008);
- 🟢 Auditoria de operações, inclusive das recusadas e de autenticação (UC-011);
- 🟢 Controle de concorrência otimista;
- 🟢 Health checks, métricas e logs correlacionados;
- ⚪ Login por OIDC com MFA e SSO (TB-013, #71);
- ⚪ Eventos de domínio e notificações (TB-004, #62);
- ⚪ Transições automáticas executadas pelo sistema (TB-003, #61).

---

## Milestone 5 — Production Ready

**Status:** 🟡 Parcialmente implementado

Preparação para uma versão estável e próxima de ambiente produtivo.

- 🟡 Imagem Docker e ambiente local com Docker Compose;
- 🟢 Pipeline de CI com testes, quality gate de cobertura e build da imagem (executada com sucesso);
- 🟢 CI com testes do console e end-to-end em navegador real, CodeQL, Dependabot e Gitleaks, com actions fixadas por SHA;
- ⚪ Publicação da imagem em registry e deployment automatizado (TB-009, #67);
- ⚪ Exportação de métricas e tracing (TB-005, #63);
- ⚪ Testes de carga e definição de objetivos de desempenho (RNF-011, #66);
- ⚪ Release 1.0.0.

---

# 3. Etapas

```text
ETAPA 00 — Visão e Definição do Produto
│
├── FASE 01 — Product Vision                 🟢
├── FASE 02 — Domain Definition              🟢
├── FASE 03 — Requirements                   🟢
├── FASE 04 — Use Cases                      🟢
├── FASE 05 — Business Rules                 🟢
├── FASE 06 — Architecture Definition        🟢
└── FASE 07 — Technical Foundation           🟢

ETAPA 01 — Núcleo do Motor
│
├── FASE 08 — Domínio (Definition, Execution, Rules)   🟢
├── FASE 09 — Persistência e migrations                🟢
├── FASE 10 — API REST                                 🟢
├── FASE 11 — Segurança                                🟢
├── FASE 12 — Auditoria                                🟢
└── FASE 13 — Qualidade (testes, arquitetura, CI)      🟢

ETAPA 02 — Segurança e Console
│
├── FASE 14 — Identidade e sessão segura (ADR-007)     🟢
├── FASE 15 — Console web (ADR-008)                    🟢
└── FASE 16 — Qualidade do console (unitários, E2E, acessibilidade, CI)   🟢

ETAPA 03 — Evolução Corporativa
│
├── FASE 17 — Validação e release 0.1.0                🟢  #58
├── FASE 18 — OIDC, MFA e SSO                          ⚪  #71
├── FASE 19 — Transições automáticas e eventos         ⚪  #61, #62
└── FASE 20 — Operação (métricas, tracing, deploy)     ⚪  #63, #67
```

A FASE 07 definiu: stack tecnológica, Java/Spring Boot, Maven, estrutura inicial do projeto, estrutura de
pacotes, configuração base, perfis de ambiente, dependências, banco de dados, estratégia de migration,
base de testes, base Docker e base de qualidade.

---

# 4. Próximos Passos

O andamento de cada item é acompanhado nas [issues do repositório](https://github.com/PabloHoDev/enterprise-workflow-engine/issues).

1. **Seguir o plano de profissionalização** (#97): ajustes rápidos, documentação e código (Fases 2 a 4) e a
   vitrine (Fase 5), além das melhorias de qualidade e segurança (#140 a #144).
2. **ETAPA 03:** priorizar OIDC/MFA (#71), transições automáticas (#61) e operação (#63, #67), rumo à
   `v1.0.0`.

## Portões de prontidão

| Portão | Situação |
| --- | --- |
| Tabelas do modelo aprovado criadas por migrations | ✅ |
| Controle de acesso testado (sessão, Basic, papel por endpoint e por Transition, CSRF) | ✅ |
| Fluxo principal de ponta a ponta com banco real e no navegador | ✅ |
| Achados da auditoria de segurança de 03/10 (A1–A4) resolvidos | ✅ |
| Console responsivo, WCAG 2 AA, todos os estados tratados, sem regra de negócio na interface | ✅ |
| Validação visual do console pelo responsável do projeto | ✅ capturas da CI (#152); defeito do diagrama corrigido (#153) |
| Aplicação publicada em ambiente remoto | ⏳ #67 |

---

# 5. Histórico de Evolução

## 2026-12-25

- Release `v0.1.0`: Milestones 2 e 3 aprovados e ETAPAS 00 a 02 concluídas. A validação visual usou capturas
  geradas pela CI (#152) e encontrou o diagrama do fluxo cortado, corrigido antes da publicação (#153).
- Antes da release, a auditoria de segurança de 16/12 foi fechada (#106 a #111, #136, #137) e a base passou a
  ser formatada automaticamente (#56).

## 2026-12-16

- Revisão da documentação: status consolidado neste roadmap, backlog e dívida técnica migrados para
  issues (#59 a #79), `CONTRIBUTING.md`, `CLAUDE.md` e templates de PR e de issue.

## 2026-12-08

- CI endurecida: actions fixadas por SHA, checkouts sem token gravado (#47) e Gitleaks em todo o
  histórico (#39).
- Alerta do CodeQL (XSS no erro 413) corrigido (#44); `SECURITY.md` com reporte privado (#48).
- Arquivos gerados removidos do repositório (#37); Dependabot agrupado e com saltos principais controlados.
- Vulnerabilidade alta do `react-router` corrigida (#25).

## 2026-10-03

- Auditoria do backend em execução: 4 achados de segurança.
- Módulo Identity e sessão segura do console (ADR-007), resolvendo os achados.
- Console web (ADR-008) com testes unitários, end-to-end e de acessibilidade.
- CI ampliada com console, end-to-end, CodeQL e Dependabot.

## 2026-10-02

- Technical Foundation implementada: Maven Wrapper, perfis, migrations, Docker, CI.
- Núcleo do motor implementado: módulos Workflow Definition, Workflow Execution, Rules e Audit.
- API REST, segurança e auditoria implementadas.
- ADR-002 a ADR-006 registrados.
- Documentação de arquitetura, qualidade e releases completada.
- Status dos milestones corrigidos para refletir o estado real do projeto.

## 2026-08-11

- Arquitetura inicial definida (ADR-001).

## 2026-08-07

- Projeto iniciado.
- Estrutura documental definida.
- Modelo de governança estabelecido.
- Roadmap inicial criado.

---

# 6. Atualização

Este documento deve ser atualizado conforme milestones e fases forem definidos ou concluídos.

Alterações de implementação são registradas em `docs/releases/CHANGELOG.md`.
