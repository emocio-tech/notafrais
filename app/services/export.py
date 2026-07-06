"""Génération des exports CSV mensuels pour la comptabilité."""
import csv
import io

from app import models
from app.services.tva import calcule_ttc, montant_tva

COLONNES = [
    "id", "date", "nom", "prenom", "email", "iban",
    "categorie", "libelle", "montant_ht", "tva", "ttc",
]


def genere_csv(annee, mois):
    """Génère le CSV des notes validées du mois (séparateur ; pour la compta)."""
    tampon = io.StringIO()
    writer = csv.writer(tampon, delimiter=";")
    writer.writerow(COLONNES)
    for note in models.notes_du_mois(annee, mois):
        if note["statut"] == models.Statut.VALIDEE:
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
                f"{montant_tva(note['montant_ht'], note['categorie']):.2f}",
                f"{calcule_ttc(note['montant_ht'], note['categorie']):.2f}",
            ])
    return tampon.getvalue()
