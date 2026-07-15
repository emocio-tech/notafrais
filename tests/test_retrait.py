"""Spécification du retrait d'une note de frais par son auteur."""
import pytest

from app import db
from app.db import Statut
from tests.fixtures import base_test, client

pytestmark = pytest.mark.skip(reason="Spécification à implémenter — supprimer cette ligne pour activer")

NOTE_SOUMISE = 6
NOTE_VALIDEE = 1


def test_retrait_note_soumise(client, base_test):
    # Préparation : la note 6 du jeu de test est au statut SOUMISE.
    # Action
    reponse = client.post(f"/notes/{NOTE_SOUMISE}/retrait")
    # Vérification
    assert reponse.status_code == 200
    with base_test.app_context():
        note = db.recuperer_note(NOTE_SOUMISE)
    assert note["statut"] == "RETIREE"


def test_retrait_note_validee_refuse(client, base_test):
    # Préparation : la note 1 du jeu de test est au statut VALIDEE.
    # Action
    reponse = client.post(f"/notes/{NOTE_VALIDEE}/retrait")
    # Vérification
    assert reponse.status_code == 409
    with base_test.app_context():
        note = db.recuperer_note(NOTE_VALIDEE)
    assert note["statut"] == Statut.VALIDEE


def test_retrait_note_consultable(client):
    # Préparation : retirer une note soumise.
    client.post(f"/notes/{NOTE_SOUMISE}/retrait")
    # Action
    reponse = client.get(f"/notes/{NOTE_SOUMISE}")
    # Vérification
    assert reponse.status_code == 200
    assert reponse.get_json()["statut"] == "RETIREE"


def test_retrait_note_hors_file_validation(client):
    # Préparation : retirer une note soumise.
    client.post(f"/notes/{NOTE_SOUMISE}/retrait")
    # Action
    notes = client.get(f"/notes?statut={Statut.SOUMISE.value}").get_json()
    # Vérification
    assert NOTE_SOUMISE not in {n["id"] for n in notes}
