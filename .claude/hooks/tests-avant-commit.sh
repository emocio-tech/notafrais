#!/usr/bin/env bash
#
# Hook PreToolUse (Bash) : si la commande demandée contient `git commit`, lance
# toute la suite de tests et bloque la commande (code 2) si un test échoue.
# Les autres commandes passent sans lancer les tests.
#
# Détail de la dernière exécution : target/hook-tests.log

entree=$(cat)

# Commande Bash demandée, extraite du JSON reçu sur l'entrée standard (sans jq).
commande=$(printf '%s' "$entree" | sed -n 's/.*"command"[[:space:]]*:[[:space:]]*"\(\([^"\\]\|\\.\)*\)".*/\1/p')

# `git [options globales] commit`, en début de commande ou après ; && || | ( ou un saut de ligne.
if ! printf '%s' "$commande" | grep -Eq '(^|[;&|(]|\\n)[[:space:]]*git([[:space:]]+-[^[:space:]]+([[:space:]]+[^-[:space:]][^[:space:]]*)?)*[[:space:]]+commit([^[:alnum:]_-]|$)'; then
    exit 0
fi

cd "${CLAUDE_PROJECT_DIR:-$(dirname "$0")/../..}" || exit 1
mkdir -p target
if ./mvnw -q test > target/hook-tests.log 2>&1; then
    exit 0
fi
echo "Commit refusé : des tests échouent (détail : target/hook-tests.log). Lancer ./mvnw test et corriger avant de commiter." >&2
exit 2
