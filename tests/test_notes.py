"""Tests des pages et de l'API des notes de frais."""
from app import db
from app.db import Statut
from tests.fixtures import base_test, client, note_restaurant, note_transport


def test_lister_notes_page_accueil(client):
    # Préparation : la base de test peuplée suffit.
    # Action
    reponse = client.get("/")
    # Vérification
    assert reponse.status_code == 200
    assert "Notes de frais" in reponse.get_data(as_text=True)


def test_recuperer_note_page_detail(client):
    # Préparation : la note 1 (Déjeuner client) existe dans le jeu de test.
    # Action
    reponse = client.get("/note/1")
    # Vérification
    assert reponse.status_code == 200
    assert "Déjeuner client" in reponse.get_data(as_text=True)


def test_lister_notes_api_jeu_complet(client):
    # Préparation : le jeu de test contient 8 notes.
    # Action
    reponse = client.get("/notes")
    # Vérification
    assert reponse.status_code == 200
    assert len(reponse.get_json()) == 8


def test_recuperer_note_api_detail(client):
    # Préparation : la note 1 est un Restaurant à 45,00 € HT.
    # Action
    donnees = client.get("/notes/1").get_json()
    # Vérification
    assert donnees["categorie"] == "Restaurant"
    assert donnees["montant_ht"] == 45.0
    assert donnees["tva"] == 4.50
    assert donnees["ttc"] == 49.50


def test_recuperer_note_api_inconnue(client):
    # Préparation : aucune note ne porte l'identifiant 9999.
    # Action
    reponse = client.get("/notes/9999")
    # Vérification
    assert reponse.status_code == 404


def test_enregistrer_note_api_creation(client, note_transport):
    # Préparation
    donnees_envoi = note_transport
    # Action
    reponse = client.post("/notes", json=donnees_envoi)
    # Vérification
    assert reponse.status_code == 201
    donnees = reponse.get_json()
    assert donnees["statut"] == Statut.SOUMISE
    assert donnees["libelle"] == "Taxi gare Montparnasse"


def test_enregistrer_note_formulaire(client, note_restaurant):
    # Préparation : montant saisi à la française, sous le plafond repas.
    formulaire = dict(note_restaurant, montant_ht="21,80")
    # Action
    reponse = client.post("/note/nouvelle", data=formulaire)
    # Vérification
    assert reponse.status_code == 302


def test_enregistrer_note_plafond_depasse(client, note_restaurant):
    # Préparation : montant repas au-delà du plafond de 30,00 € TTC.
    formulaire = dict(note_restaurant, montant_ht="32,00")
    # Action
    reponse = client.post("/note/nouvelle", data=formulaire)
    # Vérification
    assert reponse.status_code == 400
    assert "plafond repas" in reponse.get_data(as_text=True)


def test_enregistrer_note_categorie_invalide(client, note_transport):
    # Préparation : catégorie absente du référentiel.
    donnees_envoi = dict(note_transport, categorie="Abonnement")
    # Action
    reponse = client.post("/notes", json=donnees_envoi)
    # Vérification
    assert reponse.status_code == 400
    assert "catégorie inconnue" in reponse.get_json()["erreur"]


def test_changer_statut_note_validation(client, base_test):
    # Préparation : la note 6 du jeu de test est au statut SOUMISE.
    # Action
    reponse = client.post("/note/6/statut", data={"statut": "VALIDEE"})
    # Vérification
    assert reponse.status_code == 302
    with base_test.app_context():
        note = db.recuperer_note(6)
    assert note["statut"] == Statut.VALIDEE


def test_lister_notes_api_filtre_statut(client):
    # Préparation : le jeu de test contient des notes de plusieurs statuts.
    # Action
    reponse = client.get("/notes", query_string={"statut": Statut.SOUMISE.value})
    # Vérification
    assert reponse.status_code == 200
    notes = reponse.get_json()
    assert 0 < len(notes) < 8
    assert all(note["statut"] == Statut.SOUMISE for note in notes)
