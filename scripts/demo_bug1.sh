#!/usr/bin/env bash
# Reproduction du ticket #347 sur la note #17 (déjeuner client, catégorie Restaurant).
set -euo pipefail
export LC_ALL=C

BASE="${1:-http://localhost:8080}"

reponse=$(curl -s "$BASE/notes/17")
ht=$(printf '%s' "$reponse" | grep -o '"montantHt":[0-9.]*' | head -1 | cut -d: -f2)
ttc=$(printf '%s' "$reponse" | grep -o '"montantTtc":[0-9.]*' | head -1 | cut -d: -f2)

printf 'Note #17 - Restaurant - HT %.2f - TTC calcule : %.2f\n' "$ht" "$ttc"
