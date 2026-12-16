#!/usr/bin/env bash
# Traduz o título de um PR do Dependabot para Conventional Commits em português.
#
# Uso: titulo-dependabot.sh "<título>" "<branch>"
# Imprime o título traduzido, ou nada se o formato não for reconhecido (o título fica como está).
set -euo pipefail

titulo="$1"
branch="$2"

# Onde a dependência vive, a partir do ecossistema no nome da branch.
case "$branch" in
  dependabot/github_actions/*) tipo="ci(deps)";    onde=" na CI" ;;
  dependabot/docker/*)         tipo="chore(deps)"; onde=" na imagem Docker" ;;
  dependabot/maven/*)          tipo="chore(deps)"; onde=" no backend" ;;
  dependabot/npm_and_yarn/*)   tipo="chore(deps)"; onde=" no console" ;;
  *)                           tipo="chore(deps)"; onde="" ;;
esac

shopt -s nocasematch
# Prefixo de commit-message configurado no dependabot.yml, se houver.
if [[ "$titulo" =~ ^[a-z]+\(deps[^\)]*\):\ (.*)$ ]]; then
  titulo="${BASH_REMATCH[1]}"
fi

# Já traduzido: devolve como está.
if [[ "$titulo" =~ ^atualiza\  ]]; then
  echo "$1"
  exit 0
fi

# "Bump the <grupo> group [across 1 directory | in /dir] with <n> updates"
if [[ "$titulo" =~ ^bump\ the\ ([^ ]+)\ group.*\ with\ ([0-9]+)\ updates?$ ]]; then
  grupo="${BASH_REMATCH[1]}"; n="${BASH_REMATCH[2]}"
  if [[ "$n" == 1 ]]; then qtd="1 dependência"; else qtd="$n dependências"; fi
  echo "$tipo: atualiza $qtd do grupo $grupo$onde"
  exit 0
fi

# "Bump <pacote> from <a> to <b> [in /dir] [in the <grupo> group] [across N directories]"
if [[ "$titulo" =~ ^bump\ ([^ ]+)\ from\ ([^ ]+)\ to\ ([^ ]+)(\ .*)?$ ]]; then
  echo "$tipo: atualiza ${BASH_REMATCH[1]} de ${BASH_REMATCH[2]} para ${BASH_REMATCH[3]}$onde"
  exit 0
fi

# "Bump <a> and <b> [in /dir]"
if [[ "$titulo" =~ ^bump\ ([^ ]+)\ and\ ([^ ]+)(\ in\ [^ ]+)?$ ]]; then
  echo "$tipo: atualiza ${BASH_REMATCH[1]} e ${BASH_REMATCH[2]}$onde"
  exit 0
fi
