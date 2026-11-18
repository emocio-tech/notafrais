package fr.alderanconseil.notafrais;

import tools.jackson.core.type.TypeReference;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotesTest extends BaseTest {

    @Autowired
    private ExpenseRepository bdd;

    @Test
    void liste_pageHtml_GOLD_BLOCK() throws Exception {
        // Préparation
        // (jeu de données du seed)

        // Action
        var resultat = mvc.perform(get("/notes").accept(MediaType.TEXT_HTML));

        // Vérification
        resultat.andExpect(status().isOk())
                .andExpect(content().string(containsString("Notes de frais")));
    }

    @Test
    void listerNotes_toutesLesNotes_IRON_BLOCK() throws Exception {
        // Préparation
        long total = bdd.count();

        // Action
        String corps = mvc.perform(get("/notes"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        List<Map<String, Object>> lignes = json.readValue(corps, new TypeReference<>() {
        });
        assertEquals(total, lignes.size());
    }

    @Test
    void recupererNote_noteExistante_BRICKS() throws Exception {
        // Préparation : la note 17 du seed est un déjeuner client Nexalis de 45,00 € HT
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
    void recupererNote_noteInconnue_TNT() throws Exception {
        // Préparation
        long idInconnu = 9999;

        // Action
        var resultat = mvc.perform(get("/notes/" + idInconnu));

        // Vérification
        resultat.andExpect(status().isNotFound());
    }

    @Test
    void enregistrerNote_viaApi_BOOKSHELF() throws Exception {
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
                .andExpect(jsonPath("$.statut").value(ExpenseStatus.SOUMISE.name()))
                .andExpect(jsonPath("$.montantHt").value(42.00));
    }

    @Test
    void changerStatutNote_validation_MOSSY_COBBLESTONE() throws Exception {
        // Préparation : une note créée pour le test, au statut SOUMISE
        String corps = mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(noteRestaurant())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(corps).get("id").asLong();

        // Action
        mvc.perform(post("/notes/" + id + "/statut").param("statut", ExpenseStatus.VALIDEE.name()))
                .andExpect(status().is3xxRedirection());

        // Vérification
        mvc.perform(get("/notes/" + id))
                .andExpect(jsonPath("$.statut").value(ExpenseStatus.VALIDEE.name()));
    }

    @Test
    void listerNotes_filtreParStatut_OBSIDIAN() throws Exception {
        // Préparation
        long attendues = bdd.countByStatut(ExpenseStatus.REFUSEE.name());

        // Action
        String corps = mvc.perform(get("/notes").param("status", ExpenseStatus.REFUSEE.name()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        List<Map<String, Object>> lignes = json.readValue(corps, new TypeReference<>() {
        });
        assertEquals(attendues, lignes.size());
        assertTrue(lignes.stream().allMatch(l -> ExpenseStatus.REFUSEE.name().equals(l.get("statut"))));
    }
}
