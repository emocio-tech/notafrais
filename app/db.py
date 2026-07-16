"""Accès centralisé à la base SQLite de NotaFrais."""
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


def recuperer_connexion():
    """Retourne la connexion SQLite du contexte applicatif courant."""
    if "db" not in g:
        chemin = current_app.config["DATABASE"]
        g.db = sqlite3.connect(chemin, uri=chemin.startswith("file:"))
        g.db.row_factory = sqlite3.Row
        g.db.execute("PRAGMA foreign_keys = ON")
    return g.db


def fermer_connexion(e=None):
    """Ferme la connexion SQLite du contexte applicatif courant."""
    db = g.pop("db", None)
    if db is not None:
        db.close()


def init_app(app):
    """Branche la gestion de connexion et peuple la base au premier lancement."""
    app.teardown_appcontext(fermer_connexion)
    if app.testing:
        return
    db_path = Path(app.config["DATABASE"])
    if not db_path.exists():
        conn = sqlite3.connect(db_path)
        conn.executescript(SEED_SQL.read_text(encoding="utf-8"))
        conn.commit()
        conn.close()


def lister_employes():
    """Liste les employés triés par nom."""
    return recuperer_connexion().execute(
        "SELECT * FROM employes ORDER BY nom"
    ).fetchall()


def recuperer_employe(employe_id):
    """Retourne un employé, ou None s'il n'existe pas."""
    return recuperer_connexion().execute(
        "SELECT * FROM employes WHERE id = ?", (employe_id,)
    ).fetchone()


def recuperer_note(note_id):
    """Retourne une note et les informations de son employé, ou None si absente."""
    return recuperer_connexion().execute(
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
    return recuperer_connexion().execute(requete, params).fetchall()


def lister_notes_mois(annee, mois):
    """Liste les notes du mois avec les informations employé (export et rapport)."""
    debut, fin = mois_bornes(annee, mois)
    return recuperer_connexion().execute(
        "SELECT n.*, e.nom, e.prenom, e.email, e.iban FROM notes_frais n"
        " JOIN employes e ON e.id = n.employe_id"
        " WHERE n.date_note BETWEEN ? AND ? ORDER BY n.date_note, n.id",
        (debut, fin),
    ).fetchall()


def lister_notes_employe(employe_id, annee, mois):
    """Liste les notes d'un employé sur un mois donné."""
    debut, fin = mois_bornes(annee, mois)
    return recuperer_connexion().execute(
        "SELECT * FROM notes_frais"
        " WHERE employe_id = ? AND date_note BETWEEN ? AND ?"
        " ORDER BY date_note, id",
        (employe_id, debut, fin),
    ).fetchall()


def enregistrer_note(employe_id, date_note, categorie, libelle, montant_ht):
    """Insère une nouvelle note de frais au statut initial et retourne son id."""
    db = recuperer_connexion()
    cur = db.execute(
        "INSERT INTO notes_frais (employe_id, date_note, categorie, libelle, montant_ht, statut)"
        " VALUES (?, ?, ?, ?, ?, ?)",
        (employe_id, date_note, categorie, libelle, montant_ht, Statut.SOUMISE.value),
    )
    db.commit()
    return cur.lastrowid


def changer_statut_note(note_id, statut):
    """Met à jour le statut d'une note de frais."""
    db = recuperer_connexion()
    db.execute("UPDATE notes_frais SET statut = ? WHERE id = ?", (statut, note_id))
    db.commit()
