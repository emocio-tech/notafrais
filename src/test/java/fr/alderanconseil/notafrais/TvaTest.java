package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.services.ServiceTva;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TvaTest extends BaseTest {

    @Test
    void calculerTtc_categorieRestaurant() {
        // Préparation
        double montantHt = 45.00;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "restaurant");

        // Vérification
        assertEquals(49.50, ttc, 0.001);
    }

    @Test
    void calculerTtc_categorieTransport() {
        // Préparation
        double montantHt = 33.00;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "transport");

        // Vérification
        assertEquals(36.30, ttc, 0.001);
    }

    @Test
    void calculerTtc_categorieHebergement() {
        // Préparation
        double montantHt = 90.00;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "hebergement");

        // Vérification
        assertEquals(99.00, ttc, 0.001);
    }

    @Test
    void calculerTtc_categorieDivers() {
        // Préparation
        double montantHt = 50.00;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "divers");

        // Vérification
        assertEquals(60.00, ttc, 0.001);
    }

    @Test
    void calculerTtc_arrondiAuCentime() {
        // Préparation
        double montantHt = 10.01;

        // Action
        double ttc = ServiceTva.calculerTtc(montantHt, "transport");

        // Vérification
        assertEquals(11.01, ttc, 0.001);
    }
}
