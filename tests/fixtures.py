"""Fixtures partagées des tests de NotaFrais."""
import sqlite3

import pytest

from app import create_app

URI_BASE_TEST = "file:notafrais_test?mode=memory&cache=shared"

JEU_DE_TEST = """
CREATE TABLE employes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    telephone TEXT,
    iban TEXT
);

CREATE TABLE notes_frais (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    employe_id INTEGER NOT NULL REFERENCES employes(id),
    date_note TEXT NOT NULL,
    categorie TEXT NOT NULL,
    libelle TEXT NOT NULL,
    montant_ht REAL NOT NULL,
    statut TEXT NOT NULL DEFAULT 'SOUMISE'
);

INSERT INTO employes (id, nom, prenom, email, telephone, iban) VALUES
(1, 'Fabre', 'Nadia', 'nadia.fabre@alderan-conseil.fr', '06 10 20 30 41', 'FR7611808009101234567890147'),
(2, 'Roux', 'Damien', 'damien.roux@alderan-conseil.fr', '06 52 43 34 25', 'FR7630438000012340056780091'),
(3, 'Lemoine', 'Sarah', 'sarah.lemoine@alderan-conseil.fr', '07 61 70 89 98', 'FR7617806004521000300050066');

INSERT INTO notes_frais (id, employe_id, date_note, categorie, libelle, montant_ht, statut) VALUES
(1, 1, '2026-04-03', 'Restaurant', 'Déjeuner client', 45.00, 'VALIDEE'),
(2, 1, '2026-04-10', 'Transport', 'Taxi aéroport', 30.00, 'VALIDEE'),
(3, 2, '2026-04-15', 'Hébergement', 'Hôtel une nuit', 100.00, 'VALIDEE'),
(4, 2, '2026-04-20', 'Restaurant', 'Repas mission', 20.00, 'REFUSEE'),
(5, 3, '2026-04-22', 'Divers', 'Fournitures atelier', 10.00, 'VALIDEE'),
(6, 1, '2026-05-05', 'Restaurant', 'Déjeuner équipe', 25.00, 'SOUMISE'),
(7, 2, '2026-05-06', 'Transport', 'Billet TGV', 60.00, 'SOUMISE'),
(8, 3, '2026-03-30', 'Restaurant', 'Dîner projet', 22.00, 'VALIDEE');
"""


@pytest.fixture()
def base_test():
    """Fournit l'application branchée sur une base SQLite en mémoire peuplée."""
    application = create_app({"TESTING": True, "DATABASE": URI_BASE_TEST})
    gardien = sqlite3.connect(URI_BASE_TEST, uri=True)
    gardien.executescript(JEU_DE_TEST)
    yield application
    gardien.close()


@pytest.fixture()
def client(base_test):
    """Fournit un client HTTP branché sur la base de test peuplée."""
    return base_test.test_client()


@pytest.fixture()
def employe_type():
    """Fournit l'employé de référence du jeu de test."""
    return {
        "id": 1,
        "nom": "Fabre",
        "prenom": "Nadia",
        "email": "nadia.fabre@alderan-conseil.fr",
    }


@pytest.fixture()
def note_restaurant():
    """Fournit les champs d'une note Restaurant prête à enregistrer."""
    return {
        "employe_id": 2,
        "date_note": "2026-05-27",
        "categorie": "Restaurant",
        "libelle": "Déjeuner point mission",
        "montant_ht": 21.80,
    }


@pytest.fixture()
def note_transport():
    """Fournit les champs d'une note Transport prête à enregistrer."""
    return {
        "employe_id": 2,
        "date_note": "2026-05-27",
        "categorie": "Transport",
        "libelle": "Taxi gare Montparnasse",
        "montant_ht": 24.50,
    }
