"""Calculs des rapports mensuels."""
from app import db
from app.db import Statut
from app.services.tva import calculer_ttc


def calculer_totaux_mois(annee, mois):
    """Calcule le total TTC des notes validées du mois, par employé."""
    totaux = {}
    for note in db.lister_notes_mois(annee, mois):
        if note["statut"] == Statut.VALIDEE:
            cle = (note["nom"], note["prenom"])
            totaux[cle] = totaux.get(cle, 0) + calculer_ttc(
                note["montant_ht"], note["categorie"]
            )
    return [
        {"nom": nom, "prenom": prenom, "total_ttc": round(total, 2)}
        for (nom, prenom), total in sorted(totaux.items())
    ]
