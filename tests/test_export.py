"""Tests de l'export CSV mensuel."""
import csv
import io

from app.services.export import generer_csv
from tests.fixtures import base_test

ANNEE = 2026
MOIS = 4


def _lignes_csv(application, annee, mois):
    """Retourne les lignes du CSV généré sous forme de dictionnaires."""
    with application.app_context():
        contenu = generer_csv(annee, mois)
    return list(csv.DictReader(io.StringIO(contenu), delimiter=";"))


def test_generer_csv_en_tetes(base_test):
    # Préparation
    with base_test.app_context():
        # Action
        contenu = generer_csv(ANNEE, MOIS)
    # Vérification
    premiere = contenu.splitlines()[0]
    assert premiere.split(";")[:3] == ["id", "date", "nom"]


def test_generer_csv_notes_validees_uniquement(base_test):
    # Préparation : en avril 2026, les notes validées du jeu de test sont 1, 2, 3 et 5.
    attendues = {1, 2, 3, 5}
    # Action
    lignes = _lignes_csv(base_test, ANNEE, MOIS)
    # Vérification
    assert {int(ligne["id"]) for ligne in lignes} == attendues


def test_generer_csv_totaux(base_test):
    # Préparation : 49,50 + 33,00 + 110,00 + 12,00 = 204,50 € TTC attendus.
    total_attendu = 204.50
    # Action
    lignes = _lignes_csv(base_test, ANNEE, MOIS)
    # Vérification
    total_csv = round(sum(float(ligne["ttc"]) for ligne in lignes), 2)
    assert total_csv == total_attendu
