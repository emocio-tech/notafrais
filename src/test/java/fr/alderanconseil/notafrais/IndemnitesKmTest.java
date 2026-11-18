package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.exception.UnknownMileageRateException;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.model.MileageAllowance;
import fr.alderanconseil.notafrais.service.MileageAllowanceService;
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
    private MileageAllowanceService service;

    @Test
    void calculerIndemnite_baremeCinqCv_GRASS_BLOCK() {
        // Préparation : 5 CV x 100 km = 0,636 € x 100 = 63,60 €
        double distanceKm = 100;

        // Action
        MileageAllowance resultat = service.calculerIndemnite(5, distanceKm);

        // Vérification
        assertEquals(63.60, resultat.indemnite(), 0.001);
        assertEquals(5, resultat.puissanceRetenue());
        assertNull(resultat.ajustement());
    }

    @Test
    void calculerIndemnite_arrondiAuCentime_DIRT() {
        // Préparation : 3 CV x 37,5 km = 0,529 € x 37,5 = 19,8375 €, arrondi à 19,84 €
        double distanceKm = 37.5;

        // Action
        MileageAllowance resultat = service.calculerIndemnite(3, distanceKm);

        // Vérification
        assertEquals(19.84, resultat.indemnite(), 0.001);
    }

    @Test
    void calculerIndemnite_distanceNulle_COARSE_DIRT() {
        // Préparation
        double distanceKm = 0;

        // Action
        MileageAllowance resultat = service.calculerIndemnite(7, distanceKm);

        // Vérification
        assertEquals(0.0, resultat.indemnite(), 0.001);
    }

    @Test
    void calculerIndemnite_deuxCvAuTauxTroisCvEtMoins_PODZOL() {
        // Préparation : 2 CV relève de « 3 CV et moins », 0,529 € x 101 km = 53,429 €, arrondi à 53,43 €
        double distanceKm = 101;

        // Action
        MileageAllowance resultat = service.calculerIndemnite(2, distanceKm);

        // Vérification
        assertEquals(2, resultat.puissanceRetenue());
        assertEquals(53.43, resultat.indemnite(), 0.001);
        assertNull(resultat.ajustement());
    }

    @Test
    void calculerIndemnite_puissanceAuDessusDuMaximumRameneeASeptCv_COBBLESTONE() {
        // Préparation : 12 CV ramené à 7 CV, 0,697 € x 100 km = 69,70 €
        int puissanceFiscale = 12;

        // Action
        MileageAllowance resultat = service.calculerIndemnite(puissanceFiscale, 100);

        // Vérification
        assertEquals(12, resultat.puissanceFiscale());
        assertEquals(7, resultat.puissanceRetenue());
        assertEquals(69.70, resultat.indemnite(), 0.001);
        assertTrue(resultat.ajustement().contains("12 CV > 7 CV"));
    }

    @Test
    void calculerIndemnite_puissanceSousLeMinimumRameneeADeuxCv_OAK_PLANKS() {
        // Préparation : 1 CV ramené à 2 CV (« 3 CV et moins »), 0,529 € x 100 km = 52,90 €
        int puissanceFiscale = 1;

        // Action
        MileageAllowance resultat = service.calculerIndemnite(puissanceFiscale, 100);

        // Vérification
        assertEquals(2, resultat.puissanceRetenue());
        assertEquals(52.90, resultat.indemnite(), 0.001);
        assertTrue(resultat.ajustement().contains("1 CV < 2 CV"));
    }

    @Test
    void calculerIndemnite_puissanceNulleBaremeInconnu_SPRUCE_PLANKS() {
        // Préparation
        int puissanceFiscale = 0;

        // Action et vérification
        assertThrows(UnknownMileageRateException.class, () -> service.calculerIndemnite(puissanceFiscale, 100));
    }

    @Test
    void calculerIndemnite_distanceNegative_BIRCH_PLANKS() {
        // Préparation
        double distanceKm = -10;

        // Action et vérification
        assertThrows(BusinessException.class, () -> service.calculerIndemnite(5, distanceKm));
    }

    @Test
    void calculerIndemnite_viaApi_BEDROCK() throws Exception {
        // Action et vérification : 4 CV x 250 km = 0,606 € x 250 = 151,50 €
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
    void calculerIndemnite_viaApiPuissanceRamenee_SAND() throws Exception {
        // Action et vérification : 12 CV ramené à 7 CV, 0,697 € x 100 km = 69,70 €
        mvc.perform(get("/indemnites-km").param("puissanceFiscale", "12").param("distanceKm", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puissanceFiscale").value(12))
                .andExpect(jsonPath("$.puissanceRetenue").value(7))
                .andExpect(jsonPath("$.ajustement").value(containsString("12 CV > 7 CV")))
                .andExpect(jsonPath("$.indemnite").value(69.7));
    }

    @Test
    void calculerIndemnite_viaApiPuissanceNulle_RED_SAND() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissanceFiscale", "0").param("distanceKm", "100"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erreur").exists());
    }

    @Test
    void calculerIndemnite_viaApiDistanceNegative_GRAVEL() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("puissanceFiscale", "5").param("distanceKm", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").exists());
    }
}
