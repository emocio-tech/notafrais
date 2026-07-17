#!/usr/bin/env bash
#
# Création des issues NotaFrais sur le dépôt GitHub courant.
#
# Usage :
#   - à exécuter APRÈS avoir poussé le dépôt, UNE FOIS par dépôt stagiaire ;
#   - nécessite la CLI `gh` authentifiée (gh auth login) et pointant sur le
#     bon dépôt distant (voir `gh repo view`) ;
#   - lancement : bash scripts/creer_issues.sh
#
# L'issue n°1 (rename status -> statut) est la cible désignée de la première PR.

set -euo pipefail

creer() {
    local titre="$1" label="$2" corps="$3"
    echo "Création : $titre"
    gh issue create --title "$titre" --label "$label" --body "$corps"
}

creer "Uniformiser en français le paramètre \`status\` -> \`statut\`" "dette" \
"Petite incohérence FR/EN : l'endpoint de liste des notes (controleurs/ControleurNotes.java) \
expose un paramètre de requête \`status\` alors que tout le reste du domaine est en français. \
Renommer le paramètre de requête et tous ses usages (contrôleur, template liste.html, tests) en \`statut\`."

creer "Documenter l'endpoint d'export CSV (/export/{annee}/{mois})" "doc" \
"Décrire l'endpoint d'export CSV : colonnes produites, filtres appliqués (mois, notes validées) \
et un exemple d'appel avec le résultat attendu."

creer "La méthode calculerTotalMensuelEmploye n'a aucun test" "dette" \
"La méthode calculerTotalMensuelEmploye (services/ServiceRapports.java) n'est couverte par aucun test. \
Ajouter des tests couvrant : employé inconnu, aucun montant validé, et un total nominal."

creer "Le filtre par mois accepte une valeur hors bornes" "bug" \
"Le filtre par mois de la liste des notes accepte une valeur hors bornes (ex. mois=13) sans erreur claire. \
Valider l'intervalle 1-12 et renvoyer une erreur explicite."

creer "README : ajouter la procédure de lancement des tests" "doc" \
"Compléter le README avec la commande de lancement des tests : \`./mvnw test\` (et la mention des tests désactivés)."

creer "Ajouter la pagination sur la liste des notes" "feature" \
"La liste des notes affiche jusqu'à 200 lignes d'un bloc. Ajouter une pagination (taille de page et navigation)."

creer "Ajouter un filtre par catégorie sur la liste des notes" "feature" \
"Permettre de filtrer la liste des notes par catégorie (Restaurant, Transport, Hébergement, Divers)."

creer "Documenter les statuts d'une note et leurs transitions" "doc" \
"Documenter les statuts d'une note (soumise / validée / refusée) et les transitions autorisées entre eux."

creer "Harmoniser en français les libellés d'erreur de l'API JSON" "dette" \
"Uniformiser en français les libellés d'erreur renvoyés par l'API JSON pour une expérience cohérente."

creer "Ajouter un fichier .editorconfig au dépôt" "tech" \
"Ajouter un fichier .editorconfig (indentation, fins de ligne, charset) pour homogénéiser la mise en forme."

echo "Terminé."
