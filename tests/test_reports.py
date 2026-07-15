"""Tests du rapport mensuel par employé."""
from tests.fixtures import base_test, client

ANNEE = 2026
MOIS = 4


def test_rapport_mensuel_page_accessible(client):
    # Préparation : la base de test peuplée suffit.
    # Action
    reponse = client.get(f"/rapports/{ANNEE}/{MOIS}")
    # Vérification
    assert reponse.status_code == 200


def test_rapport_mensuel_totaux_par_employe(client):
    # Préparation : totaux TTC validés attendus pour avril 2026.
    attendus = {
        "Nadia Fabre": "82.50",
        "Damien Roux": "110.00",
        "Sarah Lemoine": "12.00",
    }
    # Action
    html = client.get(f"/rapports/{ANNEE}/{MOIS}").get_data(as_text=True)
    # Vérification
    for employe, total in attendus.items():
        assert employe in html
        assert total in html
