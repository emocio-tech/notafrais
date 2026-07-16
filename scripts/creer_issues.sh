#!/usr/bin/env bash
# Création du backlog GitHub de NotaFrais.
# À exécuter après avoir poussé le dépôt, une fois par dépôt stagiaire ;
# nécessite la CLI gh authentifiée (gh auth login) sur le dépôt courant.
set -euo pipefail

# Labels utilisés par le backlog (idempotent grâce à --force).
gh label create bug --color d73a4a --description "Anomalie" --force
gh label create dette --color fbca04 --description "Dette technique" --force
gh label create doc --color 0075ca --description "Documentation" --force
gh label create feature --color a2eeef --description "Nouvelle fonctionnalité" --force
gh label create tech --color c5def5 --description "Outillage technique" --force

# 1
gh issue create \
  --title "Uniformiser en français le paramètre \`status\` → \`statut\` dans la liste des notes" \
  --label dette \
  --body "Petite incohérence FR/EN dans app/routes/notes.py : l'endpoint de liste des notes (API) lit le paramètre de requête \`status\` alors que le reste du code est en français. Rename simple du paramètre de requête et de ses usages."

# 2
gh issue create \
  --title "Documenter l'endpoint d'export CSV (/export/<annee>/<mois>)" \
  --label doc \
  --body "L'export CSV mensuel n'est pas documenté : préciser les colonnes produites, les filtres appliqués (notes validées uniquement) et donner un exemple d'appel."

# 3
gh issue create \
  --title "La fonction calculer_total_mensuel_employe n'a aucun test" \
  --label dette \
  --body "La fonction calculer_total_mensuel_employe (app/services/rapports.py) n'est couverte par aucun test dans tests/. À couvrir avant de s'en servir côté paie."

# 4
gh issue create \
  --title "Le filtre par mois accepte une valeur hors bornes" \
  --label bug \
  --body "Un mois hors bornes (ex. mois=13) est accepté sans erreur claire et provoque une erreur serveur au lieu d'une réponse explicite."

# 5
gh issue create \
  --title "README : ajouter la procédure de lancement des tests" \
  --label doc \
  --body "Le README ne documente pas comment lancer la suite de tests (pytest). Ajouter la procédure dans la section installation."

# 6
gh issue create \
  --title "Ajouter la pagination sur la liste des notes" \
  --label feature \
  --body "La liste des notes est aujourd'hui tronquée à 200 lignes sans pagination. Ajouter une pagination (page + taille de page) sur la page HTML et l'API."

# 7
gh issue create \
  --title "Ajouter un filtre par catégorie sur la liste des notes" \
  --label feature \
  --body "On peut filtrer par employé, mois et statut, mais pas par catégorie de frais. Ajouter ce filtre sur la page HTML et l'API."

# 8
gh issue create \
  --title "Documenter les statuts d'une note et leurs transitions" \
  --label doc \
  --body "Documenter les statuts d'une note de frais (soumise / validée / refusée) et les transitions autorisées entre eux."

# 9
gh issue create \
  --title "Harmoniser en français les libellés d'erreur renvoyés par l'API JSON" \
  --label dette \
  --body "Les libellés d'erreur renvoyés par l'API JSON ne sont pas tous homogènes (certaines erreurs standard restent en anglais). Harmoniser en français."

# 10
gh issue create \
  --title "Ajouter un fichier .editorconfig au dépôt" \
  --label tech \
  --body "Ajouter un fichier .editorconfig (indentation, fins de ligne, encodage) pour homogénéiser les réglages d'éditeur de l'équipe."
