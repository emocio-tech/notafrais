import pytest

from app import models
from app.models import Statut

pytestmark = pytest.mark.skip(reason="Spécification à implémenter — supprimer cette ligne pour activer")

NOTE_SOUMISE = 43
NOTE_VALIDEE = 41


def test_retrait_note_soumise(client, app):
    reponse = client.post(f"/notes/{NOTE_SOUMISE}/retrait")
    assert reponse.status_code == 200
    with app.app_context():
        note = models.get_note(NOTE_SOUMISE)
    assert note["statut"] == "RETIREE"


def test_retrait_note_validee_refuse(client, app):
    reponse = client.post(f"/notes/{NOTE_VALIDEE}/retrait")
    assert reponse.status_code == 409
    with app.app_context():
        note = models.get_note(NOTE_VALIDEE)
    assert note["statut"] == Statut.VALIDEE


def test_note_retiree_reste_consultable(client):
    client.post(f"/notes/{NOTE_SOUMISE}/retrait")
    reponse = client.get(f"/notes/{NOTE_SOUMISE}")
    assert reponse.status_code == 200
    assert reponse.get_json()["statut"] == "RETIREE"


def test_note_retiree_hors_file_validation(client):
    client.post(f"/notes/{NOTE_SOUMISE}/retrait")
    notes = client.get(f"/notes?statut={Statut.SOUMISE.value}").get_json()
    assert NOTE_SOUMISE not in {n["id"] for n in notes}
