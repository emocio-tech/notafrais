from app import models
from app.models import Statut


def test_page_liste_notes(client):
    reponse = client.get("/")
    assert reponse.status_code == 200
    assert "Notes de frais" in reponse.get_data(as_text=True)


def test_page_detail_note(client):
    reponse = client.get("/note/17")
    assert reponse.status_code == 200
    assert "Déjeuner client" in reponse.get_data(as_text=True)


def test_api_liste_notes(client):
    reponse = client.get("/notes")
    assert reponse.status_code == 200
    assert len(reponse.get_json()) == 45


def test_api_detail_note(client):
    donnees = client.get("/notes/17").get_json()
    assert donnees["categorie"] == "Restaurant"
    assert donnees["montant_ht"] == 45.0
    assert "tva" in donnees
    assert "ttc" in donnees


def test_api_note_inconnue(client):
    assert client.get("/notes/9999").status_code == 404


def test_api_creation_note(client):
    reponse = client.post(
        "/notes",
        json={
            "employe_id": 2,
            "date_note": "2026-05-27",
            "categorie": "Transport",
            "libelle": "Taxi gare Montparnasse",
            "montant_ht": 24.50,
        },
    )
    assert reponse.status_code == 201
    donnees = reponse.get_json()
    assert donnees["statut"] == Statut.SOUMISE
    assert donnees["libelle"] == "Taxi gare Montparnasse"


def test_creation_note_formulaire(client):
    reponse = client.post(
        "/note/nouvelle",
        data={
            "employe_id": "4",
            "date_note": "2026-05-28",
            "categorie": "Restaurant",
            "libelle": "Déjeuner point mission",
            "montant_ht": "21,80",
        },
    )
    assert reponse.status_code == 302


def test_creation_note_repas_au_dela_du_plafond(client):
    reponse = client.post(
        "/note/nouvelle",
        data={
            "employe_id": "4",
            "date_note": "2026-06-04",
            "categorie": "Restaurant",
            "libelle": "Dîner mission Lyon",
            "montant_ht": "32,00",
        },
    )
    assert reponse.status_code == 400
    assert "plafond repas" in reponse.get_data(as_text=True)


def test_changement_statut(client, app):
    reponse = client.post("/note/28/statut", data={"statut": "VALIDEE"})
    assert reponse.status_code == 302
    with app.app_context():
        note = models.get_note(28)
    assert note["statut"] == Statut.VALIDEE
