package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.erreurs.BaremeInconnu;
import fr.alderanconseil.notafrais.erreurs.ErreurMetier;
import fr.alderanconseil.notafrais.modeles.IndemniteKm;
import fr.alderanconseil.notafrais.services.ServiceIndemnitesKm;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IndemnitesKmTest extends BaseTest {

    @Autowired
    private ServiceIndemnitesKm service;

    @Test
    void calculerIndemnite_baremeCinqCv() {
        // Préparation
        double distanceKm = 100;

        // Action
        IndemniteKm resultat = service.calculerIndemnite(5, distanceKm);

        // Vérification
        assertEquals(63.60, resultat.indemnite(), 0.001);
        assertEquals(5, resultat.puissanceRetenue());
        assertNull(resultat.ajustement());
    }

    @Test
    void calculerIndemnite_arrondiAuCentime() {
        // Préparation
        double distanceKm = 37.5;

        // Action
        IndemniteKm resultat = service.calculerIndemnite(3, distanceKm);

        // Vérification
        assertEquals(19.84, resultat.indemnite(), 0.001);
    }

    @Test
    void calculerIndemnite_distanceNulle() {
        // Préparation
        double distanceKm = 0;

        // Action
        IndemniteKm resultat = service.calculerIndemnite(7, distanceKm);

        // Vérification
        assertEquals(0.0, resultat.indemnite(), 0.001);
    }

    @Test
    void calculerIndemnite_deuxCvAuTauxTroisCvEtMoins() {
        // Préparation
        double distanceKm = 100;

        // Action
        IndemniteKm resultat = service.calculerIndemnite(2, distanceKm);

        // Vérification
        assertEquals(2, resultat.puissanceRetenue());
        assertEquals(52.90, resultat.indemnite(), 0.001);
        assertNull(resultat.ajustement());
    }

    @Test
    void calculerIndemnite_puissanceAuDessusDuMaximumRameneeASeptCv() {
        // Préparation
        int puissanceFiscale = 12;

        // Action
        IndemniteKm resultat = service.calculerIndemnite(puissanceFiscale, 100);

        // Vérification
        assertEquals(12, resultat.puissanceFiscale());
        assertEquals(7, resultat.puissanceRetenue());
        assertEquals(69.70, resultat.indemnite(), 0.001);
        assertTrue(resultat.ajustement().contains("12 CV > 7 CV"));
    }

    @Test
    void calculerIndemnite_puissanceSousLeMinimumRameneeADeuxCv() {
        // Préparation
        int puissanceFiscale = 1;

        // Action
        IndemniteKm resultat = service.calculerIndemnite(puissanceFiscale, 100);

        // Vérification
        assertEquals(2, resultat.puissanceRetenue());
        assertEquals(52.90, resultat.indemnite(), 0.001);
        assertTrue(resultat.ajustement().contains("1 CV < 2 CV"));
    }

    @Test
    void calculerIndemnite_puissanceNulleBaremeInconnu() {
        // Action et vérification
        assertThrows(BaremeInconnu.class, () -> service.calculerIndemnite(0, 100));
    }

    @Test
    void calculerIndemnite_distanceNegative() {
        // Préparation
        double distanceKm = -10;

        // Action et vérification
        assertThrows(ErreurMetier.class, () -> service.calculerIndemnite(5, distanceKm));
    }

    @Test
    void endpoint_renvoieIndemnite() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissanceFiscale", "4").param("distanceKm", "250"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puissanceFiscale").value(4))
                .andExpect(jsonPath("$.puissanceRetenue").value(4))
                .andExpect(jsonPath("$.ajustement").value(nullValue()))
                .andExpect(jsonPath("$.distanceKm").value(250.0))
                .andExpect(jsonPath("$.tauxKm").value(0.606))
                .andExpect(jsonPath("$.indemnite").value(151.5));
    }

    @Test
    void endpoint_puissanceRamenee() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissanceFiscale", "12").param("distanceKm", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puissanceFiscale").value(12))
                .andExpect(jsonPath("$.puissanceRetenue").value(7))
                .andExpect(jsonPath("$.ajustement").value(containsString("12 CV > 7 CV")))
                .andExpect(jsonPath("$.indemnite").value(69.7));
    }

    @Test
    void endpoint_puissanceNulle() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissanceFiscale", "0").param("distanceKm", "100"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erreur").exists());
    }

    @Test
    void endpoint_distanceNegative() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissanceFiscale", "5").param("distanceKm", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").exists());
    }
}
