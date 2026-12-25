# Decision Log

# Enterprise Workflow Engine

**Versão:** 0.1
**Status:** Em evolução

---

# 1. Objetivo

Registro cronológico de decisões menores tomadas durante o desenvolvimento: escolhas que não justificam um
ADR, mas cujo motivo não é evidente no código e seria perdido de outra forma.

Decisões estruturais ficam em `docs/adr/`; o resumo das decisões em vigor, em
`docs/architecture/DECISIONS.md`.

---

# 2. Registro

| ID     | Data       | Decisão                                                                                       | Motivo |
| ------ | ---------- | --------------------------------------------------------------------------------------------- | ------ |
| DL-001 | 2026-10-02 | ADRs renomeados para `ADR-NNN.md` e `PROJECT_GOVERNANCE.md` movido para `docs/`               | Todos os documentos já referenciavam esses caminhos; os arquivos estavam em outros nomes e locais. |
| DL-002 | 2026-10-02 | Maven Wrapper no modo `only-script`                                                           | Evita versionar um binário (`maven-wrapper.jar`); os scripts anteriores estavam vazios. |
| DL-003 | 2026-10-02 | `java.version` alterado de 21 para 25                                                         | Alinhamento com a stack consolidada (ADR-003). |
| DL-004 | 2026-10-02 | Erros da API no formato Problem Details (RFC 9457)                                            | Padrão suportado nativamente pelo Spring; evita um formato de erro próprio. |
| DL-005 | 2026-10-02 | Mapeamento de status: `409` para conflito com o estado atual, `422` para recusa por regra     | Distingue "tente de novo após reler" de "esta requisição não será aceita como está". |
| DL-006 | 2026-10-02 | Actor sem o papel exigido pela Transition retorna `403`                                       | É uma negação de autorização, ainda que decidida pelo domínio. |
| DL-007 | 2026-10-02 | Mensagens da API em inglês, com locale fixo                                                   | As mensagens de validação variavam conforme o locale do servidor. |
| DL-008 | 2026-10-02 | Relógio da aplicação com resolução de microssegundos                                          | Igual à do `timestamptz`: o instante devolvido numa escrita é idêntico ao lido depois. |
| DL-009 | 2026-10-02 | Variável ausente não satisfaz nenhuma Rule, inclusive `NOT_EQUALS`                            | Ausência de dado não é evidência; evita aprovação por omissão. |
| DL-010 | 2026-10-02 | Comparação numérica sempre que ambos os lados são números                                     | `10000.00` e `10000` devem ser iguais; variáveis JSON chegam como inteiro, decimal ou texto. |
| DL-011 | 2026-10-02 | `GET /workflows/{id}/actions` não avalia Rules                                                | Lista o que o processo permite a partir do State; avaliar exigiria as variáveis que só chegam com a ação. |
| DL-012 | 2026-10-02 | `ADMIN` não substitui o papel exigido por uma Transition                                      | Administrar a plataforma e decidir dentro de um processo são responsabilidades distintas. |
| DL-013 | 2026-10-02 | Auditoria de sucesso na mesma transação; de recusa, em transação própria                      | Sucesso só deve existir se a operação for efetivada; a recusa precisa sobreviver ao rollback. |
| DL-014 | 2026-10-02 | Colunas `definition_key` e `definition_version_number` duplicadas em `workflow`               | Permitem listar e filtrar sem join; são imutáveis, então não divergem. |
| DL-015 | 2026-10-02 | `audit_record` sem chaves estrangeiras                                                        | O módulo Audit não depende do modelo dos demais; o registro sobrevive ao recurso. |
| DL-016 | 2026-10-02 | ~~Testes de integração são ignorados, e não falham, sem Docker nem banco externo~~ (substituída por DL-029) | Permite build local em máquina sem Docker; o quality gate de cobertura impede que isso passe despercebido em CI. |
| DL-017 | 2026-10-02 | Quality gate de cobertura em profile Maven ativado por `CI=true`                              | Consequência de DL-016: sem os testes de integração, a cobertura local não é representativa. |
| DL-018 | 2026-10-02 | ArchUnit usado como biblioteca em testes JUnit comuns, sem o engine `archunit-junit5`         | Evita depender da compatibilidade do engine com a versão do JUnit Platform. |
| DL-019 | 2026-10-02 | springdoc desabilitado no perfil `prod`                                                       | A documentação da API não deve ficar exposta publicamente por padrão. |
| DL-020 | 2026-10-02 | Colunas `ordinal`, `state_type`, `rule_operator`, `sequence_number`, `comment_text`           | Evitam palavras-chave do SQL (`position`, `type`, `operator`, `sequence`, `comment`) como nomes de coluna. |
| DL-021 | 2026-10-03 | Limite de login por origem conta apenas falhas                                                 | Contar sucessos penalizaria escritórios inteiros atrás do mesmo IP; detectado nos testes end-to-end. |
| DL-022 | 2026-10-03 | Falha de login sempre com a mesma mensagem, inclusive para conta bloqueada ou desativada       | Não revela quais contas existem nem seu estado; a auditoria guarda o motivo real. |
| DL-023 | 2026-10-03 | `401` sem `WWW-Authenticate` quando a chamada vem do console (`X-Requested-With`)              | O desafio Basic faria o navegador abrir o próprio diálogo de login. |
| DL-024 | 2026-10-03 | Cookie CSRF `SameSite=Strict`, cookie de sessão `SameSite=Lax`                                 | O token CSRF nunca precisa sair da origem; a sessão sobrevive a links vindos de outros sites. |
| DL-025 | 2026-10-03 | Contas iniciais com senha `{noop}` só nos testes                                               | Evita o custo do BCrypt a cada requisição dos testes de integração. |
| DL-026 | 2026-10-03 | Usuário do console guardado em estado do React, não no cache do TanStack Query                 | O cache notifica de forma assíncrona: após o logout, a tela de login ainda via o usuário anterior e voltava ao painel. Detectado nos testes end-to-end. |
| DL-027 | 2026-10-03 | Itens de grid com `grid-cols-1` (colunas `minmax(0, 1fr)`)                                     | Conteúdo largo (diagrama) alargava a coluna e estourava a tela no celular. |
| DL-028 | 2026-10-03 | Componentes de interface próprios sobre Tailwind, sem biblioteca de componentes                | Poucos componentes cobrem as telas; evita peso e estilo genérico (ADR-008 §3.4). |
| DL-029 | 2026-10-03 | Testes de integração nunca são ignorados: Testcontainers com Docker, PostgreSQL embutido sem Docker, ou banco externo via `EWE_TEST_DB_URL` | Substitui DL-016. A suíte completa roda em qualquer máquina. O quality gate segue só em CI (DL-017) para não barrar ciclos locais com testes em andamento. |
| DL-030 | 2026-12-16 | Backlog técnico e dívida técnica acompanhados em GitHub Issues (labels `enhancement` e `tech-debt`); os documentos ficam como catálogo com link para a issue | Um só lugar para acompanhar o andamento, ligado aos PRs por `Closes #N`. |
| DL-031 | 2026-12-16 | Status do projeto consolidado no `ROADMAP.md`; removidos `backend-status.md`, `frontend-status.md` e `Stack_Consolidada.md` | Os arquivos de status repetiam o ROADMAP e estavam parados desde 03/10; a stack tem como fonte o ADR-003. |
| DL-032 | 2026-12-17 | Limite por origem vale também para HTTP Basic, com um só contador; o bloqueio por conta continua total, sem atraso progressivo | Corrige a #109. Atraso progressivo prenderia threads do servidor e viraria ele mesmo um vetor de negação de serviço; isentar origens que já tiveram sucesso exigiria guardar origens por conta. O risco residual está em `SECURITY.md` §4.2. |
| DL-033 | 2026-12-17 | Dois usuários de banco (dono do schema para o Flyway, aplicação só com dados) e triggers que tornam History e auditoria só de inserção | Corrige a #110. As permissões vão num callback `afterMigrate`, que roda a cada inicialização, e não numa migration: o nome do usuário varia por ambiente e tabelas novas recebem as permissões sozinhas. Os triggers protegem também quem roda com um usuário só. |
| DL-034 | 2026-12-17 | Contas iniciais só com senha em texto ou `{bcrypt}`; `{noop}` exige `allow-noop-seed-passwords`, ligado só no perfil de testes. Senhas comuns recusadas por lista local | Corrige a #111. O ADR-005 já restringia `{noop}` a `local` e `test`, mas o código aceitava em qualquer perfil; o perfil `local` usa texto, então a permissão fica só nos testes. A lista é local (sem consulta a serviço externo de senhas vazadas) e só com 12+ caracteres. |
| DL-035 | 2026-12-24 | Rules comparam pelo tipo JSON da variável: número por valor, texto exato, booleano só com `true`/`false`; texto nunca vira número, nem nas comparações de ordem | Corrige a #137. A conversão automática fazia `"007"` igual a `7` e `"00123"` não diferente de `123`, aprovando ou bloqueando Transitions sobre identificadores. Falha fechada: um valor de tipo inesperado deixa a Rule não satisfeita (`422`). O console mantém como texto o valor com zero à esquerda. O tipo explícito na Rule (`valueType`) fica para #65/#70. |
| DL-036 | 2026-12-24 | Formatação automática: Palantir Java Format via Spotless no backend e Prettier no console (2 espaços, sem ponto e vírgula, aspas simples, 120 colunas); a CI verifica as duas | Corrige a #56. O Palantir mantém o estilo que o código já tinha (4 espaços, 120 colunas), e o diff da formatação inicial fica menor que com o google-java-format (2 espaços, 100 colunas). As opções do Prettier seguem o estilo do console. O ESLint não tem regras de estilo, então não conflita. A base foi formatada num PR só de formatação, registrado no `.git-blame-ignore-revs`. |
| DL-037 | 2026-12-25 | Bloqueio em duas camadas: 5 falhas bloqueiam o par conta + IP (em memória, `429`), e a conta inteira só bloqueia com 20 falhas consecutivas; substitui o bloqueio total da DL-032 | Corrige a #136: errar a senha de alguém de propósito não trava mais o login dessa pessoa vindo de outro IP. A conta inteira continua bloqueando para conter força bruta distribuída, agora exigindo ao menos 4 origens. Atraso progressivo seguraria threads (DL-032), e CAPTCHA ou MFA dependem da #71. O par fica em memória, como o limite por IP (TD-009). Revê o número da ADR-007, que segue válida no resto. |

---

# 3. Como Registrar

1. Acrescente uma linha ao final, com o próximo identificador `DL-NNN` e a data.
2. Escreva a decisão de forma afirmativa e o motivo em uma frase.
3. Se a decisão crescer — alternativas relevantes, impacto estrutural —, promova-a a ADR e referencie-o aqui.
4. Uma decisão revertida não é apagada: registre a nova decisão citando a anterior.
