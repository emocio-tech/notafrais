package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.services.ServiceTva;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TvaTest extends BaseTest {

    @Test
    void calculerTtc_categorieRestaurant_EMERALD_BLOCK() {
        // Préparation : TVA 10 %, 45,00 € HT = 49,50 € TTC
        double montantHt = 45.00;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "restaurant");

        // Vérification
        assertEquals(49.50, ttc, 0.001);
    }

    @Test
    void calculerTtc_categorieTransport_REDSTONE_BLOCK() {
        // Préparation : TVA 10 %, 33,00 € HT = 36,30 € TTC
        double montantHt = 33.00;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "transport");

        // Vérification
        assertEquals(36.30, ttc, 0.001);
    }

    @Test
    void calculerTtc_categorieHebergement_QUARTZ_BLOCK() {
        // Préparation : TVA 10 %, 90,00 € HT = 99,00 € TTC
        double montantHt = 90.00;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "hebergement");

        // Vérification
        assertEquals(99.00, ttc, 0.001);
    }

    @Test
    void calculerTtc_categorieDivers_SLIME_BLOCK() {
        // Préparation : TVA 20 %, 50,00 € HT = 60,00 € TTC
        double montantHt = 50.00;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "divers");

        // Vérification
        assertEquals(60.00, ttc, 0.001);
    }

    @Test
    void calculerTtc_arrondiAuCentime_HAY_BLOCK() {
        // Préparation : TVA 10 %, 10,01 € HT = 11,011 € TTC, arrondi à 11,01 €
        double montantHt = 10.01;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "transport");

        // Vérification
        assertEquals(11.01, ttc, 0.001);
    }
}
