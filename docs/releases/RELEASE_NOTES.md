# Release Notes

Notas de versão do **Enterprise Workflow Engine**, escritas para quem usa ou opera a aplicação.

A lista detalhada de mudanças está em `docs/releases/CHANGELOG.md`.

---

## 0.1.0 — 2026-12-25

**Status:** publicada. Tag `v0.1.0` (`docs/product/ROADMAP.md`, FASE 17, issue #58).

Primeira versão funcional: é possível modelar um processo de aprovação, executá-lo de ponta a ponta pela
API e auditar tudo o que aconteceu.

### O que você pode fazer

- **Modelar processos.** Defina States, Transitions, quem pode executar cada ação e sob quais condições.
- **Evoluir processos com segurança.** Cada alteração é uma nova versão; execuções em andamento continuam
  na versão em que começaram.
- **Executar workflows.** Crie, inicie, avance por ações e cancele execuções. O motor recusa qualquer
  ação que o processo não permita.
- **Aplicar regras.** Condicione uma Transition a dados da execução, como o valor de uma compra.
- **Rastrear.** Consulte o histórico de cada workflow e a trilha de auditoria, que inclui as tentativas
  recusadas.
- **Usar pelo navegador.** Um console web cobre todo o ciclo: modelar e ativar processos, abrir
  solicitações, decidir, acompanhar o histórico, auditar e administrar usuários.
- **Confiar no acesso.** Login com sessão segura, bloqueio após tentativas erradas, troca de senha e
  revogação imediata de acesso.

### Segurança

Antes da publicação, uma auditoria do código inteiro encontrou e corrigiu, com teste para cada caso:

- quem executava uma ação podia reescrever as variáveis avaliadas pelas Rules e contornar a regra;
- qualquer usuário podia iniciar ou cancelar o Workflow de outra pessoa, e todos viam todos os Workflows
  (agora cada pessoa vê os que criou e os dos processos em que um papel seu atua; fora disso, `404`);
- falhas em HTTP Basic não contavam no limite por origem, e errar a senha de alguém de propósito bloqueava
  a conta dessa pessoa (agora o bloqueio vale para o par conta + IP, e a conta inteira só bloqueia com
  falhas vindas de várias origens);
- a aplicação conectava ao banco como dona do schema (agora há um usuário só para as migrations, e History e
  auditoria só aceitam inserção);
- caminhos fora da API eram públicos por padrão (agora a aplicação nega tudo o que não foi liberado).

A lista completa está no `CHANGELOG.md` e em `docs/architecture/SECURITY.md`.

### Atenção ao integrar

- **Números como números.** As Rules comparam pelo tipo JSON da variável: o texto `"15000"` não satisfaz
  `amount > 10000`, e `"007"` não é igual a `7`. Envie valores numéricos sem aspas (BR-053).
- **Senhas.** A política recusa senhas com menos de 12 caracteres e as que estão na lista de senhas comuns e
  vazadas.

### Como começar

Veja o `README.md` na raiz do repositório para subir o ambiente local e executar o exemplo de aprovação
de compras. A referência da API está em `docs/architecture/API_DESIGN.md` e, com a aplicação no ar, em
`/swagger-ui.html`.

### Requisitos

- Java 25 e PostgreSQL 18, ou Docker.

### Limitações conhecidas

- Sem MFA nem login único (SSO); a integração com um provedor de identidade está planejada (TD-001).
- O limite de falhas de login por IP e o bloqueio por conta + IP valem por instância; em produção, aplique
  também limite no gateway (TD-009).
- Não há transições automáticas nem notificações; toda mudança de State parte de uma ação de um usuário.

A lista completa está em `docs/releases/TECHNICAL_DEBT.md`.

### Compatibilidade

Primeira versão: não há migração a partir de versões anteriores. Enquanto a versão for `0.x`, a API pode
sofrer mudanças incompatíveis entre versões `MINOR` (`docs/releases/VERSIONING.md`).
