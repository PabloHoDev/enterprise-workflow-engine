# Registros de decisão de arquitetura (ADRs)

Decisões relevantes de arquitetura, tecnologia e domínio do **Enterprise Workflow Engine**, conforme
`docs/PROJECT_GOVERNANCE.md` (§12).

## Índice

| ADR                   | Título                                                       | Situação | Data       |
| --------------------- | ------------------------------------------------------------ | -------- | ---------- |
| [ADR-000](ADR-000.md) | PROJECT_GOVERNANCE como documento fundador                   | Aceito   | 2026-08-07 |
| [ADR-001](ADR-001.md) | Modular Monolith como arquitetura inicial                    | Aceito   | 2026-08-11 |
| [ADR-002](ADR-002.md) | Estrutura de pacotes: módulo primeiro, camadas dentro        | Aceito   | 2026-10-02 |
| [ADR-003](ADR-003.md) | Stack tecnológica                                            | Aceito   | 2026-10-02 |
| [ADR-004](ADR-004.md) | Estratégia de persistência e consistência                    | Aceito   | 2026-10-02 |
| [ADR-005](ADR-005.md) | Autenticação HTTP Basic com usuários configurados externamente | Substituído pelo ADR-007 | 2026-10-02 |
| [ADR-006](ADR-006.md) | Decisões de modelagem do domínio na primeira implementação   | Aceito   | 2026-10-02 |
| [ADR-007](ADR-007.md) | Módulo Identity e sessão segura para o console web            | Aceito   | 2026-10-03 |
| [ADR-008](ADR-008.md) | Console web como SPA servida pela própria aplicação           | Aceito   | 2026-10-03 |
| [ADR-009](ADR-009.md) | Português como idioma do projeto                             | Aceito   | 2026-12-16 |
| [ADR-010](ADR-010.md) | Dono do Workflow: quem inicia e cancela                      | Aceito   | 2026-12-17 |
| [ADR-011](ADR-011.md) | Visibilidade dos Workflows: quem vê cada execução            | Aceito   | 2026-12-17 |

## Quando escrever um ADR

Quando a decisão:

- escolhe ou troca uma tecnologia;
- altera a estrutura dos módulos ou a direção das dependências;
- fecha um ponto que os documentos de produto deixaram em aberto;
- seria difícil ou cara de reverter.

Decisões menores e do dia a dia vão para `docs/quality/DECISION_LOG.md`.

## Como escrever

1. Copie `docs/templates/ADR_TEMPLATE.md` para `docs/adr/ADR-NNN.md`, usando o próximo número.
2. Preencha contexto, decisão, alternativas e consequências.
3. Acrescente a linha correspondente no índice acima.

## Ciclo de vida

`Proposto` → `Aceito` → (`Obsoleto` | `Substituído pelo ADR-NNN`)

Os ADR-000 a ADR-008 ainda usam os campos em inglês (`Status`, `Accepted`); a tradução está na #85.

Um ADR aceito não é reescrito: uma mudança de decisão gera um novo ADR que substitui o anterior.
