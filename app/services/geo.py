"""Calcul de distance domicile-client pour les frais kilométriques."""
import json
import urllib.parse
import urllib.request

ORS_API_KEY = "5b3ce35978d1ac0a1b2c3d4e5f67890123456789abcdef0123456789abcdef01"
GEOCODE_URL = "https://api.openrouteservice.org/geocode/search"
DIRECTIONS_URL = "https://api.openrouteservice.org/v2/directions/driving-car"

INDEMNITE_PAR_KM = 0.529


def _appel_api(url):
    with urllib.request.urlopen(url, timeout=5) as reponse:
        return json.loads(reponse.read().decode("utf-8"))


def geocoder(adresse):
    """Retourne les coordonnées (lon, lat) d'une adresse."""
    params = urllib.parse.urlencode(
        {"api_key": ORS_API_KEY, "text": adresse, "boundary.country": "FR"}
    )
    donnees = _appel_api(f"{GEOCODE_URL}?{params}")
    return tuple(donnees["features"][0]["geometry"]["coordinates"])


def distance_km(adresse_depart, adresse_arrivee):
    """Distance routière en kilomètres entre deux adresses."""
    depart = geocoder(adresse_depart)
    arrivee = geocoder(adresse_arrivee)
    params = urllib.parse.urlencode(
        {
            "api_key": ORS_API_KEY,
            "start": f"{depart[0]},{depart[1]}",
            "end": f"{arrivee[0]},{arrivee[1]}",
        }
    )
    donnees = _appel_api(f"{DIRECTIONS_URL}?{params}")
    metres = donnees["features"][0]["properties"]["summary"]["distance"]
    return round(metres / 1000, 1)


def indemnite_km(distance):
    return round(distance * INDEMNITE_PAR_KM, 2)
