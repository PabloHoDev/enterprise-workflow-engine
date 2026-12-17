# Como este projeto evoluiu

Este repositório não nasceu profissional. O histórico do Git mostra isso, e este documento não tenta
esconder: conta o que aconteceu, o que deu errado e o que mudou na forma de trabalhar. Todo fato aqui tem
link para a issue, o PR ou o commit que o comprova.

A evolução do código e a do processo andam juntas, e as duas refletem a evolução de quem o constrói.

---

## Em números

| Período               | Commits | Como entravam na `main`                                         |
| --------------------- | ------- | --------------------------------------------------------------- |
| ago/2026              | 73      | direto, pela interface web do GitHub                            |
| set–out/2026          | 361     | direto, sem PR, sem revisão, sem CI obrigatória                 |
| dez/2026 em diante    | 32+     | só por Pull Request, com CI verde e *squash merge*              |

Dos 466 commits do histórico, 432 têm mensagens genéricas como `Update README.md` ou `Create ROADMAP.md`.
O histórico não foi reescrito: ele é a prova do ponto de partida (decisão registrada na
[#97](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/97)).

---

## Fase 1 — Documentação primeiro (agosto de 2026)

O projeto começou pelo produto: visão, domínio, requisitos, casos de uso, regras de negócio e as primeiras
ADRs, escritos antes de qualquer código. Essa parte se sustentou bem e ainda guia o projeto.

O processo, não. Os arquivos eram criados e editados um a um pela interface do GitHub. O primeiro dia tem
`Create ROADMAP.md` seguido de `Delete ROADMAP.md`. Cada salvamento virou um commit, sem agrupamento nem
mensagem que explicasse o porquê.

## Fase 2 — Construção (setembro e outubro de 2026)

O backend e o console foram construídos nesse período: módulos, regras, segurança, testes de arquitetura,
testes de integração com PostgreSQL real, console React e testes de navegador. O produto ficou completo e
testado.

O processo continuou invisível:

- 361 commits direto na `main`, sem Pull Request, sem revisão e sem a CI como portão;
- arquivos gerados enviados por engano: 58 arquivos de `frontend/node_modules/.bin` e a saída do build do
  Maven ([#36](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/36));
- três nomes diferentes de autor nos commits
  ([#90](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/90));
- documentação e PRs misturando inglês e português.

## Fase 3 — Profissionalização (dezembro de 2026)

O objetivo deixou de ser só "funcionar" e passou a ser "funcionar de um jeito que outra pessoa possa
confiar, revisar e manter". O plano está na
[#97](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/97) e foi executado em fases:

- **Fluxo de empresa:** a `main` protegida, sem push direto nem force-push; tudo entra por PR com
  template, CI obrigatória (8 verificações), branch atualizada e *squash merge*; branches apagadas após o
  merge.
- **Histórico legível:** Conventional Commits em português, um assunto por PR, cada PR ligado à sua issue.
- **Idioma decidido:** a ideia inicial de escrever em inglês nunca foi seguida de forma consistente e deixou
  uma mistura de idiomas. A decisão foi revista: o português virou o idioma oficial, com um plano para
  refazer o que ficou em inglês ([ADR-009](adr/ADR-009.md)).
- **Segurança contínua:** Gitleaks e CodeQL na CI, Dependabot com alertas e atualizações agrupadas, secret
  scanning com bloqueio de push e canal privado para relatar vulnerabilidades.
- **Auditoria de segurança** do código inteiro, arquivo por arquivo. Ela confirmou que o projeto só usa
  dados sintéticos e não tem segredos no histórico, e transformou cada risco encontrado em issue.

---

## Incidentes

Problemas reais que aconteceram, como foram resolvidos e o que mudou depois. O formato é o de um
*post-mortem* curto: o objetivo é aprender, não achar culpados.

### CI do console travada por vulnerabilidade no react-router

- **O que aconteceu:** todos os PRs passaram a falhar no passo `npm audit` do console.
- **Causa:** dois alertas de segurança no `react-router` 8.0.0–8.5.0, dependência de produção do console.
  O Dependabot propunha a 8.5.0, que ainda estava na faixa afetada.
- **Correção:** subir para a 8.5.3 e corrigir, no mesmo PR, o contraste de um botão apontado pelo teste de
  acessibilidade ([#24](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/24) →
  [#25](https://github.com/PabloHoDev/enterprise-workflow-engine/pull/25)).
- **O que mudou:** a CI barra dependência vulnerável antes do merge, e isso foi mantido como regra.

### Dependabot propondo TypeScript 7 incompatível

- **O que aconteceu:** um grupo de 15 atualizações ficou travado porque o `npm ci` falhava com `ERESOLVE`.
- **Causa:** o `typescript-eslint` ainda não aceitava o TypeScript 7.
- **Correção:** o Dependabot passou a segurar o salto de versão principal do TypeScript até o ecossistema
  acompanhar ([#22](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/22) →
  [#23](https://github.com/PabloHoDev/enterprise-workflow-engine/pull/23)).
- **O que mudou:** atualização de versão principal é decisão, não automatismo.

### Arquivos gerados dentro do repositório

- **O que aconteceu:** `node_modules/.bin` e `target/` estavam versionados, apesar de estarem no
  `.gitignore`.
- **Causa:** foram enviados pela interface web antes de a regra existir, e o Git continua acompanhando o que
  já entrou.
- **Correção:** os arquivos saíram do repositório
  ([#36](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/36) →
  [#37](https://github.com/PabloHoDev/enterprise-workflow-engine/pull/37)). Não havia segredo neles.
- **O que mudou:** nada mais é enviado pela interface web; tudo passa por branch e PR.

### Tradução de títulos do Dependabot parada

- **O que aconteceu:** o workflow que traduz para o português os títulos dos PRs do Dependabot falhou 21
  vezes seguidas com `startup_failure`.
- **Causa:** o gatilho `pull_request_target` passou a ser bloqueado por padrão em repositórios públicos.
- **Correção:** trocar pelo gatilho `pull_request`, que roda com permissões mínimas
  ([#103](https://github.com/PabloHoDev/enterprise-workflow-engine/pull/103)).
- **O que mudou:** a investigação começa pelo motivo da falha na plataforma, não por tentativas às cegas.

### Dependências vulneráveis no lockfile do console

- **O que aconteceu:** ao ligar os alertas do Dependabot, apareceram uma vulnerabilidade crítica e outras
  altas em `cross-spawn`, `zod` e `semver`.
- **Causa:** dependências transitivas de desenvolvimento, presas no lockfile em versões antigas.
- **Correção:** atualizar o lockfile; `npm audit` voltou a zero
  ([#104](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/104) →
  [#105](https://github.com/PabloHoDev/enterprise-workflow-engine/pull/105)).
- **O que mudou:** os alertas ficaram ligados, então o problema aparece quando surge e não meses depois.

### CodeQL falhando em atualizações separadas

- **O que aconteceu:** dois PRs do Dependabot, um para o `init` e outro para o `analyze` do CodeQL, falharam.
- **Causa:** todos os passos do `codeql-action` precisam estar na mesma versão, e cada PR atualizava só um.
- **Correção:** um grupo no Dependabot para atualizá-los juntos; os PRs avulsos foram fechados
  ([#112](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/112) →
  [#113](https://github.com/PabloHoDev/enterprise-workflow-engine/pull/113)).
- **O que mudou:** dependências que precisam andar juntas são agrupadas.

### Regra de negócio contornável pela API

- **O que aconteceu:** a auditoria de segurança mostrou que um gestor podia aprovar uma compra acima do
  limite. Bastava reenviar o valor (`amount`) menor junto com a ação, e a regra avaliava o valor novo.
- **Causa:** as variáveis enviadas na ação substituíam as existentes antes da avaliação das regras. Pior:
  havia um teste garantindo esse comportamento, como se fosse uma "renegociação" legítima.
- **Correção:** uma ação agora só acrescenta variáveis; alterar uma existente é recusado com `422` e fica
  na auditoria (regra BR-050). O ataque virou teste automatizado
  ([#106](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/106) →
  [#116](https://github.com/PabloHoDev/enterprise-workflow-engine/pull/116)).
- **O que mudou:** teste verde não prova que a regra está certa. Regra de negócio também precisa ser
  revisada pelo olhar de quem quer burlá-la.

### CI vermelha por limite do Docker Hub

- **O que aconteceu:** os jobs de backend, end-to-end e imagem falharam na `main` e em PRs que só mexiam em
  documentação.
- **Causa:** o Docker Hub respondeu `429 Too Many Requests`. Os runners do GitHub baixam imagens de forma
  anônima e dividem esse limite.
- **Correção:** os testes de integração passaram a usar o PostgreSQL embutido, e as imagens do end-to-end e do
  build passaram a vir do espelho público do Docker Hub
  ([#121](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/121) →
  [#122](https://github.com/PabloHoDev/enterprise-workflow-engine/pull/122)).
- **O que mudou:** a primeira pergunta diante de uma CI vermelha passou a ser "o que falhou de verdade?".
  Rodar de novo sem ler o log só esconde a causa, e um serviço externo não pode decidir sozinho se a CI passa.
- **E depois:** no mesmo dia, o build da imagem bateu no limite do Maven Central, porque baixava o Maven e
  todas as dependências a cada execução. As camadas da imagem passaram a ficar no cache do GitHub Actions, e
  as dependências só são baixadas de novo quando o `pom.xml` muda
  ([#123](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/123)).

---

## Riscos conhecidos, ainda abertos

Encontrados na auditoria de segurança e registrados para correção, em ordem de prioridade:

| Issue | Risco |
| ----- | ----- |
| [#107](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/107) | Cancelar e iniciar workflow não exigem autorização |
| [#108](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/108) | Qualquer usuário autenticado vê todos os workflows |
| [#109](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/109) | HTTP Basic sem limite por origem permite bloquear contas |
| [#110](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/110) | O mesmo usuário do banco migra o schema e roda a aplicação |
| [#111](https://github.com/PabloHoDev/enterprise-workflow-engine/issues/111) | Endurecimentos de baixo risco |

Eles ficam visíveis de propósito: saber o que ainda falta faz parte de entregar com responsabilidade.

---

## O que ficou de aprendizado

- **Processo é parte do produto.** Código bom com histórico ilegível parece código amador, porque ninguém
  consegue revisar como ele chegou até ali.
- **A CI só protege se for obrigatória.** Enquanto era possível commitar direto na `main`, ela informava;
  com a branch protegida, ela decide.
- **Segurança se verifica, não se presume.** O bug mais sério estava coberto por um teste que passava.
- **Decisões mudam, e tudo bem, desde que fiquem registradas.** A troca de idioma virou ADR, e não uma
  reescrita silenciosa.
- **Errar em público, com registro, ensina mais do que acertar em silêncio.**
