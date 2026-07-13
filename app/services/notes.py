"""Logique métier des notes de frais."""
from app import db
from app.db import Statut
from app.services.tva import calcule_ttc, montant_tva

CATEGORIES = ["Restaurant", "Transport", "Hébergement", "Divers"]

STATUTS_DECISION = (Statut.VALIDEE.value, Statut.REFUSEE.value)


def _completer_montants(note):
    """Complète une note avec ses montants TVA et TTC calculés."""
    complet = dict(note)
    complet["tva"] = montant_tva(note["montant_ht"], note["categorie"])
    complet["ttc"] = calcule_ttc(note["montant_ht"], note["categorie"])
    return complet


def lister_notes(employe_id=None, mois=None, statut=None):
    """Liste les notes de frais avec montants calculés, filtres optionnels."""
    return [_completer_montants(n) for n in db.lister_notes(employe_id, mois, statut)]


def recuperer_note(note_id):
    """Retourne le détail d'une note avec ses montants calculés, ou None."""
    note = db.recuperer_note(note_id)
    if note is None:
        return None
    return _completer_montants(note)


def enregistrer_note(employe_id, date_note, categorie, libelle, montant_ht):
    """Enregistre une nouvelle note de frais et retourne son détail."""
    note_id = db.enregistrer_note(employe_id, date_note, categorie, libelle, montant_ht)
    return recuperer_note(note_id)


def changer_statut_note(note_id, statut):
    """Applique une décision de validation ou de refus à une note."""
    db.changer_statut_note(note_id, statut)
