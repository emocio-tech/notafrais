package fr.alderanconseil.notafrais;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Indemnités kilométriques branchées sur les notes de frais : création, restitution,
 * rapports et export.
 */
class NotesIndemnitesKmTest extends BaseTest {

    private String creer(Map<String, Object> note) throws Exception {
        return json.writeValueAsString(note);
    }

    @Test
    void enregistrerNote_deplacementVoitureMontantCalcule_IRON_ORE() throws Exception {
        // Préparation : 5 CV x 100 km = 63,60 €, le montant saisi est ignoré
        Map<String, Object> note = noteDeplacementVoiture(100);
        note.put("montantHt", 999.00);

        // Action
        String corps = mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON).content(creer(note)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.indemniteKm.puissanceRetenue").value(5))
                .andExpect(jsonPath("$.indemniteKm.ajustement").value(nullValue()))
                .andExpect(jsonPath("$.indemniteKm.indemnite").value(63.6))
                .andReturn().getResponse().getContentAsString();

        // Vérification
        long id = json.readTree(corps).get("id").asLong();
        mvc.perform(get("/notes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montantHt").value(63.6))
                .andExpect(jsonPath("$.tva").value(0.0))
                .andExpect(jsonPath("$.montantTtc").value(63.6))
                .andExpect(jsonPath("$.distanceKm").value(100.0));
    }

    @Test
    void enregistrerNote_deplacementVoiturePuissanceRamenee_COAL_ORE() throws Exception {
        // Préparation : l'employé 3 a un véhicule de 9 CV, ramené à 7 CV : 0,697 € x 100 km = 69,70 €
        Map<String, Object> note = noteDeplacementVoiture(100);
        note.put("employeId", 3L);

        // Action
        String corps = mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON).content(creer(note)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.indemniteKm.puissanceFiscale").value(9))
                .andExpect(jsonPath("$.indemniteKm.puissanceRetenue").value(7))
                .andExpect(jsonPath("$.indemniteKm.ajustement").value(containsString("9 CV > 7 CV")))
                .andExpect(jsonPath("$.indemniteKm.indemnite").value(69.7))
                .andReturn().getResponse().getContentAsString();

        // Vérification
        long id = json.readTree(corps).get("id").asLong();
        mvc.perform(get("/notes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montantHt").value(69.7))
                .andExpect(jsonPath("$.distanceKm").value(100.0));
    }

    @Test
    void enregistrerNote_deplacementViaFormulaire_OAK_LOG() throws Exception {
        // Préparation : employé 3 (9 CV ramené à 7 CV), sans montant : 0,697 € x 100 km = 69,70 €

        // Action : l'ajustement de puissance est signalé après la redirection
        String page = mvc.perform(post("/notes").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("employeId", "3")
                        .param("date", "2026-05-15")
                        .param("categorie", "Transport")
                        .param("libelle", "Visite client Massy en voiture")
                        .param("montantHt", "")
                        .param("distanceKm", "100"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("information", containsString("9 CV > 7 CV")))
                .andReturn().getResponse().getRedirectedUrl();

        // Vérification
        mvc.perform(get(page))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montantHt").value(69.7))
                .andExpect(jsonPath("$.distanceKm").value(100.0));
    }

    @Test
    void formulaireNouvelle_baremeParEmploye_BIRCH_LOG() throws Exception {
        // Préparation
        // (jeu de données du seed)

        // Action
        String page = mvc.perform(get("/notes/nouvelle"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification : Camille Lemoine 5 CV, Nathan Girard 9 CV ramené à 7 CV,
        // Manon Roy sans véhicule (aucun barème)
        assertTrue(page.contains("data-puissance=\"5\" data-puissance-retenue=\"5\" data-taux=\"0.636\">Camille Lemoine"));
        assertTrue(page.contains("data-puissance=\"9\" data-puissance-retenue=\"7\" data-taux=\"0.697\">Nathan Girard"));
        assertTrue(page.contains("<option value=\"6\">Manon Roy</option>"));
    }

    @Test
    void calculerIndemniteEmploye_puissanceDeLEmploye_OAK_LEAVES() throws Exception {
        // Action et vérification : l'employé 3 a un véhicule de 9 CV, ramené à 7 CV
        mvc.perform(get("/indemnites-km").param("employeId", "3").param("distanceKm", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puissanceFiscale").value(9))
                .andExpect(jsonPath("$.puissanceRetenue").value(7))
                .andExpect(jsonPath("$.ajustement").value(containsString("9 CV > 7 CV")))
                .andExpect(jsonPath("$.indemnite").value(69.7));
    }

    @Test
    void calculerIndemniteEmploye_sansPuissanceFiscale_SPONGE() throws Exception {
        // Action et vérification : l'employé 6 n'a pas de véhicule déclaré
        mvc.perform(get("/indemnites-km").param("employeId", "6").param("distanceKm", "100"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erreur").value(containsString("puissance fiscale")));
    }

    @Test
    void calculerIndemniteEmploye_employeInconnu_GLASS() throws Exception {
        // Action et vérification
        mvc.perform(get("/indemnites-km").param("employeId", "9999").param("distanceKm", "100"))
                .andExpect(status().isNotFound());
    }

    @Test
    void enregistrerNote_deplacementSansPuissanceFiscale_LAPIS_ORE() throws Exception {
        // Préparation : l'employé 6 n'a pas de véhicule déclaré
        Map<String, Object> note = noteDeplacementVoiture(100);
        note.put("employeId", 6L);

        // Action et vérification
        mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON).content(creer(note)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erreur").value(containsString("puissance fiscale")));
    }

    @Test
    void enregistrerNote_distanceHorsTransport_LAPIS_BLOCK() throws Exception {
        // Préparation
        Map<String, Object> note = noteDeplacementVoiture(100);
        note.put("categorie", "Restaurant");

        // Action et vérification
        mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON).content(creer(note)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erreur").exists());
    }

    @Test
    void enregistrerNote_sansMontantNiDistance_SANDSTONE() throws Exception {
        // Préparation
        Map<String, Object> note = noteTransport();
        note.remove("montantHt");

        // Action et vérification
        mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON).content(creer(note)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").exists());
    }

    @Test
    void calculerRapportMensuel_indemniteSansTva_NOTE_BLOCK() throws Exception {
        // Préparation : en mars, Adam Faure a un déjeuner (41,60 € HT, TVA 10 % = 45,76 € TTC)
        // et une indemnité kilométrique de 52,40 €, sans TVA : 45,76 € + 52,40 € = 98,16 €
        double attendu = 98.16;

        // Action et vérification
        mvc.perform(get("/rapports/2026/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.employe == 'Adam Faure')].totalTtc").value(contains(closeTo(attendu, 0.01))));
    }

    @Test
    void genererExportMensuel_indemniteSansTvaAvecDistance_WHITE_WOOL() throws Exception {
        // Préparation
        // (jeu de données du seed : la note 15 est l'indemnité kilométrique de 52,40 € pour 78,8 km)

        // Action
        String csv = mvc.perform(get("/export/2026/3"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        assertTrue(csv.startsWith("id;date;employe;categorie;libelle;montant_ht;tva;ttc;distance_km"));
        String[] ligne = csv.lines().filter(l -> l.startsWith("15;")).findFirst().orElseThrow().split(";");
        assertArrayEquals(new String[]{"52.40", "0.00", "52.40", "78.8"},
                Arrays.copyOfRange(ligne, 5, 9));
    }
}
