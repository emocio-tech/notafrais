from app.services.tva import calculer_ttc, calculer_tva, recuperer_taux_tva


def test_ttc_restaurant():
    assert calculer_ttc(45.00, "restaurant") == 49.50


def test_ttc_transport():
    assert calculer_ttc(100.00, "transport") == 110.00


def test_ttc_hebergement():
    assert calculer_ttc(80.00, "hebergement") == 88.00


def test_ttc_divers():
    assert calculer_ttc(50.00, "divers") == 60.00


def test_taux_categorie_inconnue():
    assert recuperer_taux_tva("abonnement") == 0.20


def test_calculer_tva_restaurant():
    assert calculer_tva(45.00, "restaurant") == 4.50
