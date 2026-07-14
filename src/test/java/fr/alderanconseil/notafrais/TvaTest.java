package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.services.ServiceTva;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TvaTest {

    @Test
    void ttcRestaurant() {
        assertEquals(49.50, ServiceTva.calculerTtc(45.00, "restaurant"), 0.001);
    }

    @Test
    void ttcTransport() {
        assertEquals(36.30, ServiceTva.calculerTtc(33.00, "transport"), 0.001);
    }

    @Test
    void ttcHebergement() {
        assertEquals(99.00, ServiceTva.calculerTtc(90.00, "hebergement"), 0.001);
    }

    @Test
    void ttcDivers() {
        assertEquals(60.00, ServiceTva.calculerTtc(50.00, "divers"), 0.001);
    }

    @Test
    void arrondiAuCentime() {
        assertEquals(11.01, ServiceTva.calculerTtc(10.01, "transport"), 0.001);
    }
}
