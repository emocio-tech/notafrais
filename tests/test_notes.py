from app import models


def test_page_liste_notes(client):
    reponse = client.get("/")
    assert reponse.status_code == 200
    assert "Notes de frais" in reponse.get_data(as_text=True)


def test_page_detail_note(client):
    reponse = client.get("/note/8")
    assert reponse.status_code == 200
    assert "Déjeuner client Sogelis" in reponse.get_data(as_text=True)


def test_api_liste_notes(client):
    reponse = client.get("/notes")
    assert reponse.status_code == 200
    assert len(reponse.get_json()) == 10


def test_api_detail_note(client):
    donnees = client.get("/notes/8").get_json()
    assert donnees["categorie"] == "Restaurant"
    assert donnees["montant_ht"] == 54.0
    assert "tva" in donnees
    assert "ttc" in donnees


def test_api_note_inconnue(client):
    assert client.get("/notes/9999").status_code == 404


def test_api_creation_note(client):
    reponse = client.post(
        "/notes",
        json={
            "employe_id": 2,
            "date_note": "2026-01-21",
            "categorie": "Transport",
            "libelle": "Taxi gare Montparnasse",
            "montant_ht": 24.50,
        },
    )
    assert reponse.status_code == 201
    donnees = reponse.get_json()
    assert donnees["statut"] == "soumise"
    assert donnees["libelle"] == "Taxi gare Montparnasse"


def test_creation_note_formulaire(client):
    reponse = client.post(
        "/note/nouvelle",
        data={
            "employe_id": "4",
            "date_note": "2026-01-21",
            "categorie": "Restaurant",
            "libelle": "Déjeuner point mission",
            "montant_ht": "31,80",
        },
    )
    assert reponse.status_code == 302


def test_changement_statut(client, app):
    reponse = client.post("/note/10/statut", data={"statut": "validée"})
    assert reponse.status_code == 302
    with app.app_context():
        note = models.get_note(10)
    assert note["statut"] == "validée"
