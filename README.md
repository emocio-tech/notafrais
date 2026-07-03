# NotaFrais

Application interne de gestion des notes de frais d'Alderan Conseil.

## Prérequis

- Python 3.8+
- pip

## Installation

    python -m venv .venv
    source .venv/bin/activate
    pip install -r requirements.txt

## Lancement

    flask --app app run

L'application répond sur http://127.0.0.1:5000/ — la base SQLite est créée et
peuplée automatiquement au premier lancement.

Ancienne commande (historique) : `python manage.py runserver`

## API

- `GET /notes` — liste des notes (filtres : `employe`, `mois`, `statut`)
- `GET /notes/<id>` — détail d'une note
- `POST /notes` — création d'une note

## Exports

- `/export/<annee>/<mois>` — export CSV des notes validées du mois
- `/rapports/<annee>/<mois>` — rapport mensuel par employé

## Déploiement

Voir la procédure sur le wiki interne : http://wiki.alderan.local/notafrais

## Contact

Julien Moreau (DSI) — j.moreau@alderan-conseil.fr
