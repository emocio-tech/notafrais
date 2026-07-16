"""Calculs des rapports mensuels."""
from app import db
from app.db import Statut
from app.erreurs import NoteIntrouvable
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


def calculer_total_mensuel_employe(employe_id, annee, mois):
    """Calcule le total TTC des notes validées d'un employé sur un mois.

    Retourne 0 si l'employé n'a aucune note validée sur la période.

    Lève : NoteIntrouvable.
    """
    if db.recuperer_employe(employe_id) is None:
        raise NoteIntrouvable(f"employé {employe_id} introuvable")
    total = 0.0
    for note in db.lister_notes_employe(employe_id, annee, mois):
        if note["statut"] == Statut.VALIDEE:
            total += calculer_ttc(note["montant_ht"], note["categorie"])
    return round(total, 2)
