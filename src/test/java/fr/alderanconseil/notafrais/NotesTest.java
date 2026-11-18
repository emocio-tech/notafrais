package fr.alderanconseil.notafrais;

import com.fasterxml.jackson.core.type.TypeReference;
import fr.alderanconseil.notafrais.modeles.Statut;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class NotesTest extends BaseTest {

    @Test
    void liste_pageHtml() throws Exception {
        // Préparation
        // (jeu de données du seed)

        // Action
        var resultat = mvc.perform(get("/notes").accept(MediaType.TEXT_HTML));

        // Vérification
        resultat.andExpect(status().isOk())
                .andExpect(content().string(containsString("Notes de frais")));
    }

    @Test
    void listerNotes_toutesLesNotes() throws Exception {
        // Préparation
        Integer total = jdbc.queryForObject("SELECT count(*) FROM notes", Integer.class);

        // Action
        String corps = mvc.perform(get("/notes"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Vérification
        List<Map<String, Object>> lignes = json.readValue(corps, new TypeReference<>() {
        });
        assertEquals(total.intValue(), lignes.size());
    }

    @Test
    void recupererNote_noteExistante() throws Exception {
        // Préparation
        long id = 17;

        // Action
        var resultat = mvc.perform(get("/notes/" + id));

        // Vérification
        resultat.andExpect(status().isOk())
                .andExpect(jsonPath("$.categorie").value("Restaurant"))
                .andExpect(jsonPath("$.montantHt").value(45.00))
                .andExpect(jsonPath("$.libelle").value("Déjeuner client Nexalis"));
    }

    @Test
    void recupererNote_noteInconnue() throws Exception {
        // Préparation
        long idInconnu = 9999;

        // Action
        var resultat = mvc.perform(get("/notes/" + idInconnu));

        // Vérification
        resultat.andExpect(status().isNotFound());
    }

    @Test
    void enregistrerNote_viaApi() throws Exception {
        // Préparation
        Map<String, Object> nouvelle = noteTransport();

        // Action
        String corps = mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(nouvelle)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Vérification
        long id = json.readTree(corps).get("id").asLong();
        mvc.perform(get("/notes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value(Statut.SOUMISE.name()))
                .andExpect(jsonPath("$.montantHt").value(42.00));
    }

    @Test
    void changerStatutNote_validation() throws Exception {
        // Préparation
        long id = 2;

        // Action
        mvc.perform(post("/notes/" + id + "/statut").param("statut", Statut.VALIDEE.name()))
                .andExpect(status().is3xxRedirection());

        // Vérification
        mvc.perform(get("/notes/" + id))
                .andExpect(jsonPath("$.statut").value(Statut.VALIDEE.name()));
    }

    @Test
    void listerNotes_filtreParStatut() throws Exception {
        // Préparation
        Integer attendues = jdbc.queryForObject(
                "SELECT count(*) FROM notes WHERE statut = ?", Integer.class, Statut.REFUSEE.name());

        // Action
        String corps = mvc.perform(get("/notes").param("status", Statut.REFUSEE.name()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        List<Map<String, Object>> lignes = json.readValue(corps, new TypeReference<>() {
        });
        assertEquals(attendues.intValue(), lignes.size());
        assertTrue(lignes.stream().allMatch(l -> Statut.REFUSEE.name().equals(l.get("statut"))));
    }

    @Test
    @DisplayName("Le formulaire de création rappelle le plafond repas configuré (30 €), pas une valeur en dur")
    void nouvelle_rappellePlafondConfigure() throws Exception {
        // Action
        var resultat = mvc.perform(get("/notes/nouvelle").accept(MediaType.TEXT_HTML));

        // Vérification
        resultat.andExpect(status().isOk())
                .andExpect(view().name("nouvelle"))
                .andExpect(model().attribute("plafondRepas", 30.0))
                .andExpect(content().string(containsString("30,00")))
                .andExpect(content().string(not(containsString("25 "))));
    }

    @Test
    @DisplayName("Un repas au-delà du plafond saisi par formulaire réaffiche le formulaire avec l'erreur et le plafond")
    void creerDepuisFormulaire_repasAuDelaDuPlafond() throws Exception {
        // Préparation : 40 € HT de restaurant = 44 € TTC, au-delà des 30 € autorisés
        String montantHt = "40.00";

        // Action
        var resultat = mvc.perform(post("/notes")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("employeId", String.valueOf(employeType()))
                .param("date", "2026-05-12")
                .param("categorie", "Restaurant")
                .param("libelle", "Dîner client")
                .param("montantHt", montantHt));

        // Vérification
        resultat.andExpect(status().isOk())
                .andExpect(view().name("nouvelle"))
                .andExpect(model().attributeExists("erreur"))
                .andExpect(model().attribute("plafondRepas", 30.0));
    }
}
