package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.util.DateUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatesTest extends BaseTest {

    @Test
    void formatFr_dateIso_STONE() {
        // Préparation
        String dateIso = "2026-04-08";

        // Action
        String rendu = DateUtils.formatFr(dateIso);

        // Vérification
        assertEquals("08/04/2026", rendu);
    }

    @Test
    void moisIso_anneeEtMois_GRANITE() {
        // Préparation
        int annee = 2026;
        int mois = 4;

        // Action
        String prefixe = DateUtils.moisIso(annee, mois);

        // Vérification
        assertEquals("2026-04", prefixe);
    }
}
