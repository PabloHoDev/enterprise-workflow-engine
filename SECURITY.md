# Política de segurança

## Versões com suporte

O projeto está em desenvolvimento (`0.1.0-SNAPSHOT`). Só a branch `main` recebe correções de segurança.

| Versão | Suporte |
|---|---|
| `main` | ✅ |
| outras branches e versões antigas | ❌ |

## Como reportar uma vulnerabilidade

**Não abra uma issue pública** com os detalhes de uma falha de segurança.

1. Use o reporte privado do GitHub: aba **Security** → **Report a vulnerability**. Só os mantenedores veem o relato.
2. Se essa opção não aparecer, abra uma issue pedindo um canal de contato, **sem descrever a falha**.

Inclua, se possível:

- o que é afetado (endpoint, tela, dependência) e o impacto;
- os passos para reproduzir;
- a versão ou o commit testado.

## O que esperar

- Confirmação de recebimento em até 7 dias.
- Correção priorizada pela gravidade, com crédito a quem reportou, se quiser.
- A divulgação pública acontece depois que a correção estiver na `main`.

## Modelo de segurança

Autenticação, autorização por papel, cabeçalhos, rastreabilidade, limites de requisição e as verificações automáticas da CI (CodeQL, Gitleaks, `npm audit`, Dependabot) estão descritos em [`docs/architecture/SECURITY.md`](docs/architecture/SECURITY.md).
