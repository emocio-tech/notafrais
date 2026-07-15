"""Tests des calculs de TVA et de TTC."""
from app.services.tva import calculer_ttc, calculer_tva, recuperer_taux_tva


def test_calculer_ttc_restaurant():
    # Préparation
    montant_ht = 45.00
    # Action
    ttc = calculer_ttc(montant_ht, "restaurant")
    # Vérification
    assert ttc == 49.50


def test_calculer_ttc_transport():
    # Préparation
    montant_ht = 100.00
    # Action
    ttc = calculer_ttc(montant_ht, "transport")
    # Vérification
    assert ttc == 110.00


def test_calculer_ttc_hebergement():
    # Préparation
    montant_ht = 80.00
    # Action
    ttc = calculer_ttc(montant_ht, "hebergement")
    # Vérification
    assert ttc == 88.00


def test_calculer_ttc_divers():
    # Préparation
    montant_ht = 50.00
    # Action
    ttc = calculer_ttc(montant_ht, "divers")
    # Vérification
    assert ttc == 60.00


def test_recuperer_taux_tva_categorie_inconnue():
    # Préparation
    categorie = "abonnement"
    # Action
    taux = recuperer_taux_tva(categorie)
    # Vérification
    assert taux == 0.20


def test_calculer_tva_restaurant():
    # Préparation
    montant_ht = 45.00
    # Action
    tva = calculer_tva(montant_ht, "restaurant")
    # Vérification
    assert tva == 4.50
