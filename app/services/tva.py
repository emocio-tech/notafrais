"""Calculs de TVA et de montants TTC."""
import unicodedata

TAUX_TVA = {
    "restaurant": 0.10,
    "transport": 0.10,
    "hebergement": 0.10,
    "divers": 0.20,
}

TAUX_DEFAUT = 0.20


def _normalise_categorie(categorie):
    """Ramène la catégorie en minuscules sans accents (ticket #347)."""
    decompose = unicodedata.normalize("NFD", categorie.lower())
    return "".join(c for c in decompose if not unicodedata.combining(c))


def taux_tva(categorie):
    """Retourne le taux de TVA applicable à une catégorie de frais."""
    return TAUX_TVA.get(_normalise_categorie(categorie), TAUX_DEFAUT)


def montant_tva(montant_ht, categorie):
    return round(montant_ht * taux_tva(categorie), 2)


def calcule_ttc(montant_ht, categorie):
    """Calcule le montant TTC à partir du montant HT et de la catégorie."""
    return round(montant_ht * (1 + taux_tva(categorie)), 2)
