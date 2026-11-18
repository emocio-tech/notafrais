package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.erreurs.BaremeInconnu;
import fr.alderanconseil.notafrais.erreurs.ErreurMetier;
import fr.alderanconseil.notafrais.services.ServiceIndemnitesKm;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IndemnitesKmTest extends BaseTest {

    @Autowired
    private ServiceIndemnitesKm service;

    @Test
    void calculerIndemnite_puissance5Cv() {
        // Préparation
        double distanceKm = 100.0;

        // Action
        double indemnite = service.calculerIndemnite(5, distanceKm);

        // Vérification
        assertEquals(63.60, indemnite, 0.001);
    }

    @Test
    void calculerIndemnite_puissance3Cv() {
        // Préparation
        double distanceKm = 42.0;

        // Action
        double indemnite = service.calculerIndemnite(3, distanceKm);

        // Vérification
        assertEquals(22.22, indemnite, 0.001);
    }

    @Test
    void calculerIndemnite_auDelaDe7CvAppliqueLeTaux7Cv() {
        // Préparation
        double distanceKm = 100.0;

        // Action
        double indemnite = service.calculerIndemnite(11, distanceKm);

        // Vérification
        assertEquals(69.70, indemnite, 0.001);
    }

    @Test
    void calculerIndemnite_arrondiAuCentime() {
        // Préparation
        double distanceKm = 12.3;

        // Action
        double indemnite = service.calculerIndemnite(4, distanceKm);

        // Vérification : 12,3 × 0,606 = 7,4538
        assertEquals(7.45, indemnite, 0.001);
    }

    @Test
    void calculerIndemnite_baremeInconnu() {
        // Action et vérification
        assertThrows(BaremeInconnu.class, () -> service.calculerIndemnite(2, 100.0));
    }

    @Test
    void calculerIndemnite_distanceNulle() {
        // Action et vérification
        assertThrows(ErreurMetier.class, () -> service.calculerIndemnite(5, 0.0));
    }

    @Test
    void endpoint_renvoieLeDetailDuCalcul() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissance", "6").param("distance", "250"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puissanceFiscale").value(6))
                .andExpect(jsonPath("$.distanceKm").value(250.0))
                .andExpect(jsonPath("$.tauxParKm").value(0.665))
                .andExpect(jsonPath("$.indemnite").value(166.25));
    }

    @Test
    void endpoint_baremeInconnu() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissance", "1").param("distance", "50"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erreur").exists());
    }

    @Test
    void endpoint_distanceNegative() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissance", "5").param("distance", "-10"))
                .andExpect(status().isBadRequest());
    }
}
