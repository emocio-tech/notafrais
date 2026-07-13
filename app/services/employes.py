"""Logique métier des employés."""
from app import db


def lister_employes():
    """Liste les employés triés par nom."""
    return db.lister_employes()
