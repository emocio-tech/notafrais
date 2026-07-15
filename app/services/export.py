"""Génération des exports CSV mensuels pour la comptabilité."""
import csv
import io

from app import db
from app.db import Statut
from app.services.tva import calculer_ttc, calculer_tva

COLONNES = [
    "id", "date", "nom", "prenom", "email", "iban",
    "categorie", "libelle", "montant_ht", "tva", "ttc",
]


def generer_csv(annee, mois):
    """Génère le CSV des notes validées du mois (séparateur ; pour la compta)."""
    tampon = io.StringIO()
    writer = csv.writer(tampon, delimiter=";")
    writer.writerow(COLONNES)
    for note in db.lister_notes_mois(annee, mois):
        if note["statut"] == Statut.VALIDEE:
            writer.writerow([
                note["id"],
                note["date_note"],
                note["nom"],
                note["prenom"],
                note["email"],
                note["iban"],
                note["categorie"],
                note["libelle"],
                f"{note['montant_ht']:.2f}",
                f"{calculer_tva(note['montant_ht'], note['categorie']):.2f}",
                f"{calculer_ttc(note['montant_ht'], note['categorie']):.2f}",
            ])
    return tampon.getvalue()
