from app.services.tva import calcule_ttc, montant_tva, taux_tva


def test_ttc_restaurant():
    assert calcule_ttc(45.00, "restaurant") == 49.50


def test_ttc_transport():
    assert calcule_ttc(100.00, "transport") == 110.00


def test_ttc_hebergement():
    assert calcule_ttc(80.00, "hebergement") == 88.00


def test_ttc_divers():
    assert calcule_ttc(50.00, "divers") == 60.00


def test_taux_categorie_inconnue():
    assert taux_tva("abonnement") == 0.20


def test_montant_tva_restaurant():
    assert montant_tva(45.00, "restaurant") == 4.50
