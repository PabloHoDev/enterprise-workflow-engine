# Documentação

Índice da documentação do **Enterprise Workflow Engine**. Para rodar o projeto, comece pelo
[README](../README.md); para contribuir, pelo [CONTRIBUTING](../CONTRIBUTING.md).

## Por onde começar

| Quero...                                   | Leia                                                         |
| ------------------------------------------ | ------------------------------------------------------------ |
| entender o problema e o produto            | [Visão](product/VISION.md) → [Domínio](product/DOMAIN.md)    |
| entender como o sistema é organizado       | [Arquitetura](architecture/ARCHITECTURE.md) → [Módulos](architecture/MODULES.md) |
| integrar pela API                          | [API](architecture/API_DESIGN.md) e `/swagger-ui.html` com a aplicação no ar |
| saber por que algo é como é                | [Decisões em vigor](architecture/DECISIONS.md)               |
| saber o que vem a seguir                   | [Roadmap](product/ROADMAP.md) e as issues do repositório     |

## Produto — `product/`

| Documento                                   | Conteúdo                                                   |
| ------------------------------------------- | ---------------------------------------------------------- |
| [VISION.md](product/VISION.md)              | problema, público, proposta de valor e escopo              |
| [DOMAIN.md](product/DOMAIN.md)              | linguagem ubíqua: Definition, Workflow, State, Transition, Rule, Actor |
| [REQUIREMENTS.md](product/REQUIREMENTS.md)  | requisitos funcionais (RF) e não funcionais (RNF)          |
| [USE_CASES.md](product/USE_CASES.md)        | casos de uso (UC)                                          |
| [BUSINESS_RULES.md](product/BUSINESS_RULES.md) | regras de negócio (BR)                                  |
| [ROADMAP.md](product/ROADMAP.md)            | milestones, etapas, status e histórico                     |
| [TECHNICAL_BACKLOG.md](product/TECHNICAL_BACKLOG.md) | catálogo de melhorias (TB), cada uma com sua issue |

## Arquitetura — `architecture/`

| Documento                                        | Conteúdo                                              |
| ------------------------------------------------ | ----------------------------------------------------- |
| [ARCHITECTURE.md](architecture/ARCHITECTURE.md)  | estilo, camadas, fluxos e restrições                  |
| [MODULES.md](architecture/MODULES.md)            | responsabilidades e contratos de cada módulo          |
| [DATA_MODEL.md](architecture/DATA_MODEL.md)      | tabelas, chaves e integridade                         |
| [API_DESIGN.md](architecture/API_DESIGN.md)      | recursos, erros (Problem Details) e autenticação      |
| [SECURITY.md](architecture/SECURITY.md)          | modelo de ameaças, autenticação, autorização, sessão  |
| [DEPLOYMENT.md](architecture/DEPLOYMENT.md)      | ambientes, configuração, imagem e operação            |

## Decisões

Cada tipo de decisão tem um lugar:

| Onde                                            | O quê                                                         |
| ----------------------------------------------- | ------------------------------------------------------------- |
| [adr/](adr/README.md)                           | decisões estruturais, com contexto, alternativas e consequências |
| [DECISIONS.md](architecture/DECISIONS.md)       | resumo das decisões em vigor e das adiadas, com o registro de cada uma |
| [DECISION_LOG.md](quality/DECISION_LOG.md)      | decisões menores, em ordem cronológica                        |

## Qualidade — `quality/`

| Documento                                          | Conteúdo                                         |
| -------------------------------------------------- | ------------------------------------------------ |
| [TEST_STRATEGY.md](quality/TEST_STRATEGY.md)       | pirâmide de testes, bancos de teste, E2E e acessibilidade |
| [CODE_STANDARDS.md](quality/CODE_STANDARDS.md)     | padrões de código                                |
| [DEFINITION_OF_DONE.md](quality/DEFINITION_OF_DONE.md) | critérios para considerar uma entrega pronta |
| [CHECKLISTS.md](quality/CHECKLISTS.md)             | checklists de validação de etapa                 |

## Releases — `releases/`

| Documento                                        | Conteúdo                                         |
| ------------------------------------------------ | ------------------------------------------------ |
| [CHANGELOG.md](releases/CHANGELOG.md)            | mudanças por versão (Keep a Changelog)           |
| [RELEASE_NOTES.md](releases/RELEASE_NOTES.md)    | notas de versão para quem usa ou opera           |
| [VERSIONING.md](releases/VERSIONING.md)          | política de versionamento semântico              |
| [TECHNICAL_DEBT.md](releases/TECHNICAL_DEBT.md)  | limitações conhecidas (TD), cada uma com sua issue |

## Governança e modelos

- [EVOLUCAO.md](EVOLUCAO.md): como o projeto evoluiu, incidentes reais e riscos ainda abertos.
- [PROJECT_GOVERNANCE.md](PROJECT_GOVERNANCE.md): princípios, fases, quality gates e gestão de decisões.
- [templates/](templates/): modelos de ADR, checklist e fase.
- [images/](images/): capturas do console usadas no README.
