import csv
import io

from app import models
from app.models import Statut
from app.services.export import genere_csv
from app.services.tva import calcule_ttc

ANNEE = 2026
MOIS = 4


def _lignes_csv(app, annee, mois):
    with app.app_context():
        contenu = genere_csv(annee, mois)
    return list(csv.DictReader(io.StringIO(contenu), delimiter=";"))


def _notes_validees(app, annee, mois):
    with app.app_context():
        notes = models.notes_du_mois(annee, mois)
    return [n for n in notes if n["statut"] == Statut.VALIDEE]


def test_export_en_tetes(app):
    with app.app_context():
        contenu = genere_csv(ANNEE, MOIS)
    premiere = contenu.splitlines()[0]
    assert premiere.split(";")[:3] == ["id", "date", "nom"]


def test_export_ne_contient_que_les_notes_validees(app):
    attendues = {n["id"] for n in _notes_validees(app, ANNEE, MOIS)}
    assert attendues, "le jeu de données doit contenir des notes validées"
    lignes = _lignes_csv(app, ANNEE, MOIS)
    assert {int(ligne["id"]) for ligne in lignes} == attendues


def test_export_totaux_corrects(app):
    notes = _notes_validees(app, ANNEE, MOIS)
    total_attendu = round(
        sum(calcule_ttc(n["montant_ht"], n["categorie"]) for n in notes), 2
    )
    lignes = _lignes_csv(app, ANNEE, MOIS)
    total_csv = round(sum(float(ligne["ttc"]) for ligne in lignes), 2)
    assert total_csv == total_attendu
