"""Calcul de distance domicile-client pour les frais kilométriques."""
import json
import os
import urllib.parse
import urllib.request

from app.erreurs import CleApiManquante

GEOCODE_URL = "https://api.openrouteservice.org/geocode/search"
DIRECTIONS_URL = "https://api.openrouteservice.org/v2/directions/driving-car"

INDEMNITE_PAR_KM = 0.529


def _recuperer_cle():
    """Retourne la clé d'API lue dans l'environnement.

    Lève : CleApiManquante.
    """
    cle = os.environ.get("GEO_API_KEY")
    if not cle:
        raise CleApiManquante("variable d'environnement GEO_API_KEY absente")
    return cle


def _appeler_api(url):
    """Appelle l'API distante et retourne la réponse JSON décodée."""
    with urllib.request.urlopen(url, timeout=5) as reponse:
        return json.loads(reponse.read().decode("utf-8"))


def recuperer_coordonnees(adresse):
    """Retourne les coordonnées (lon, lat) d'une adresse.

    Lève : CleApiManquante.
    """
    params = urllib.parse.urlencode(
        {"api_key": _recuperer_cle(), "text": adresse, "boundary.country": "FR"}
    )
    donnees = _appeler_api(f"{GEOCODE_URL}?{params}")
    return tuple(donnees["features"][0]["geometry"]["coordinates"])


def calculer_distance_km(adresse_depart, adresse_arrivee):
    """Calcule la distance routière en kilomètres entre deux adresses.

    Lève : CleApiManquante.
    """
    depart = recuperer_coordonnees(adresse_depart)
    arrivee = recuperer_coordonnees(adresse_arrivee)
    params = urllib.parse.urlencode(
        {
            "api_key": _recuperer_cle(),
            "start": f"{depart[0]},{depart[1]}",
            "end": f"{arrivee[0]},{arrivee[1]}",
        }
    )
    donnees = _appeler_api(f"{DIRECTIONS_URL}?{params}")
    metres = donnees["features"][0]["properties"]["summary"]["distance"]
    return round(metres / 1000, 1)


def calculer_indemnite_km(distance):
    """Calcule l'indemnité kilométrique correspondant à une distance."""
    return round(distance * INDEMNITE_PAR_KM, 2)
