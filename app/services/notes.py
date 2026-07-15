"""Logique métier des notes de frais."""
from flask import current_app

from app import db
from app.db import Statut
from app.erreurs import (
    CategorieInvalide,
    NoteIntrouvable,
    PlafondDepasse,
    StatutInvalide,
)
from app.services.tva import calculer_ttc, calculer_tva

CATEGORIES = ["Restaurant", "Transport", "Hébergement", "Divers"]

STATUTS_DECISION = (Statut.VALIDEE.value, Statut.REFUSEE.value)


def _completer_montants(note):
    """Complète une note avec ses montants TVA et TTC calculés."""
    complet = dict(note)
    complet["tva"] = calculer_tva(note["montant_ht"], note["categorie"])
    complet["ttc"] = calculer_ttc(note["montant_ht"], note["categorie"])
    return complet


def lister_notes(employe_id=None, mois=None, statut=None):
    """Liste les notes de frais avec montants calculés, filtres optionnels."""
    return [_completer_montants(n) for n in db.lister_notes(employe_id, mois, statut)]


def recuperer_note(note_id):
    """Retourne le détail d'une note avec ses montants calculés.

    Lève : NoteIntrouvable.
    """
    note = db.recuperer_note(note_id)
    if note is None:
        raise NoteIntrouvable(f"note {note_id} introuvable")
    return _completer_montants(note)


def valider_nouvelle_note(categorie, montant_ht):
    """Valide la catégorie et le montant d'une note avant enregistrement.

    Lève : CategorieInvalide, PlafondDepasse.
    """
    if categorie not in CATEGORIES:
        raise CategorieInvalide(f"catégorie inconnue : {categorie}")
    if (
        categorie == "Restaurant"
        and calculer_ttc(montant_ht, categorie)
        > current_app.config["PLAFOND_REPAS_EUR"]
    ):
        raise PlafondDepasse("Le montant dépasse le plafond repas (30,00 €).")


def enregistrer_note(employe_id, date_note, categorie, libelle, montant_ht):
    """Enregistre une nouvelle note de frais et retourne son détail.

    Lève : CategorieInvalide, PlafondDepasse.
    """
    valider_nouvelle_note(categorie, montant_ht)
    note_id = db.enregistrer_note(employe_id, date_note, categorie, libelle, montant_ht)
    return recuperer_note(note_id)


def changer_statut_note(note_id, statut):
    """Applique une décision de validation ou de refus à une note.

    Lève : NoteIntrouvable, StatutInvalide.
    """
    if statut not in STATUTS_DECISION:
        raise StatutInvalide(f"statut de décision inconnu : {statut}")
    recuperer_note(note_id)
    db.changer_statut_note(note_id, statut)
