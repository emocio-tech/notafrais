from app import models
from app.models import Statut
from app.services.tva import calcule_ttc

ANNEE = 2026
MOIS = 4


def test_rapport_page_repond(client):
    assert client.get(f"/rapports/{ANNEE}/{MOIS}").status_code == 200


def test_rapport_mensuel_par_employe(client, app):
    with app.app_context():
        notes = [
            n
            for n in models.notes_du_mois(ANNEE, MOIS)
            if n["statut"] == Statut.VALIDEE
        ]
    totaux = {}
    for n in notes:
        cle = (n["prenom"], n["nom"])
        totaux[cle] = round(
            totaux.get(cle, 0) + calcule_ttc(n["montant_ht"], n["categorie"]), 2
        )
    assert totaux, "le jeu de données doit contenir des notes validées"
    html = client.get(f"/rapports/{ANNEE}/{MOIS}").get_data(as_text=True)
    for (prenom, nom), total in totaux.items():
        assert f"{prenom} {nom}" in html
        assert f"{total:.2f}" in html
