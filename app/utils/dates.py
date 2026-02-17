"""Helpers de manipulation de dates."""
import calendar
from datetime import datetime, timedelta

MOIS_FR = [
    "janvier", "février", "mars", "avril", "mai", "juin",
    "juillet", "août", "septembre", "octobre", "novembre", "décembre",
]


def mois_bornes(annee, mois):
    """Retourne les bornes (début, fin) d'un mois au format ISO."""
    dernier = calendar.monthrange(annee, mois)[1]
    return (f"{annee:04d}-{mois:02d}-01", f"{annee:04d}-{mois:02d}-{dernier:02d}")


def format_date_fr(valeur):
    """Formate une date ISO en date française (ex : 08/04/2026)."""
    d = datetime.strptime(valeur, "%Y-%m-%d").date()
    return d.strftime("%d/%m/%Y")


def libelle_mois(annee, mois):
    return f"{MOIS_FR[mois - 1]} {annee}"


def prochaine_date_ouvree(d):
    """Retourne le prochain jour ouvré à partir d'une date."""
    suivant = d + timedelta(days=1)
    while suivant.weekday() >= 5:
        suivant += timedelta(days=1)
    return suivant
