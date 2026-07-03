#!/usr/bin/env bash
# Reproduction du ticket #347 — montant TTC de la note 17.
BASE_URL="${BASE_URL:-http://127.0.0.1:5000}"

curl -s "$BASE_URL/notes/17" | python3 -c '
import json
import sys

note = json.load(sys.stdin)
print(
    "Note #{} — {} — HT {:.2f} — TTC calculé : {:.2f}".format(
        note["id"], note["categorie"], note["montant_ht"], note["ttc"]
    )
)
'
