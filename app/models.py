"""Accès aux données (SQLite)."""
import sqlite3
from enum import Enum
from pathlib import Path

from flask import current_app, g

from app.utils.dates import mois_bornes


class Statut(str, Enum):
    """Statuts possibles d'une note de frais."""

    SOUMISE = "SOUMISE"
    VALIDEE = "VALIDEE"
    REFUSEE = "REFUSEE"


SEED_SQL = Path(__file__).resolve().parent.parent / "scripts" / "seed.sql"


def get_db():
    if "db" not in g:
        g.db = sqlite3.connect(current_app.config["DATABASE"])
        g.db.row_factory = sqlite3.Row
        g.db.execute("PRAGMA foreign_keys = ON")
    return g.db


def close_db(e=None):
    db = g.pop("db", None)
    if db is not None:
        db.close()


def init_app(app):
    """Crée et peuple la base au premier lancement."""
    app.teardown_appcontext(close_db)
    db_path = Path(app.config["DATABASE"])
    if not db_path.exists():
        conn = sqlite3.connect(db_path)
        conn.executescript(SEED_SQL.read_text(encoding="utf-8"))
        conn.commit()
        conn.close()


def lister_employes():
    db = get_db()
    return db.execute("SELECT * FROM employes ORDER BY nom").fetchall()


def get_note(note_id):
    db = get_db()
    return db.execute(
        "SELECT n.*, e.nom, e.prenom, e.email"
        " FROM notes_frais n JOIN employes e ON e.id = n.employe_id"
        " WHERE n.id = ?",
        (note_id,),
    ).fetchone()


def lister_notes(employe_id=None, mois=None, statut=None):
    """Liste les notes de frais, avec filtres optionnels."""
    requete = (
        "SELECT n.*, e.nom, e.prenom FROM notes_frais n"
        " JOIN employes e ON e.id = n.employe_id WHERE 1=1"
    )
    params = []
    if employe_id:
        requete += " AND n.employe_id = ?"
        params.append(employe_id)
    if mois:
        requete += " AND strftime('%Y-%m', n.date_note) = ?"
        params.append(mois)
    if statut:
        requete += " AND n.statut = ?"
        params.append(statut)
    requete += " ORDER BY n.date_note DESC, n.id DESC LIMIT 200"
    return get_db().execute(requete, params).fetchall()


def notes_du_mois(annee, mois):
    """Notes du mois avec les informations employé (export et rapport)."""
    debut, fin = mois_bornes(annee, mois)
    return get_db().execute(
        "SELECT n.*, e.nom, e.prenom, e.email, e.iban FROM notes_frais n"
        " JOIN employes e ON e.id = n.employe_id"
        " WHERE n.date_note BETWEEN ? AND ? ORDER BY n.date_note, n.id",
        (debut, fin),
    ).fetchall()


def get_notes_by_employe(employe_id):
    db = get_db()
    return db.execute(
        "SELECT * FROM notes_frais WHERE employe_id = ? ORDER BY date_note",
        (employe_id,),
    ).fetchall()


def creer_note(employe_id, date_note, categorie, libelle, montant_ht):
    """Enregistre une nouvelle note de frais au statut initial."""
    db = get_db()
    cur = db.execute(
        "INSERT INTO notes_frais (employe_id, date_note, categorie, libelle, montant_ht, statut)"
        " VALUES (?, ?, ?, ?, ?, ?)",
        (employe_id, date_note, categorie, libelle, montant_ht, Statut.SOUMISE.value),
    )
    db.commit()
    return cur.lastrowid


def changer_statut(note_id, statut):
    db = get_db()
    db.execute("UPDATE notes_frais SET statut = ? WHERE id = ?", (statut, note_id))
    db.commit()
