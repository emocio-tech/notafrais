package fr.alderanconseil.notafrais;

import com.fasterxml.jackson.core.type.TypeReference;
import fr.alderanconseil.notafrais.modeles.Statut;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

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

class NotesTest extends BaseDeTest {

    @Test
    void pageListeAccessible() throws Exception {
        mvc.perform(get("/notes").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Notes de frais")));
    }

    @Test
    void apiListeToutesLesNotes() throws Exception {
        Integer total = jdbc.queryForObject("SELECT count(*) FROM notes", Integer.class);
        String corps = mvc.perform(get("/notes"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Map<String, Object>> lignes = json.readValue(corps, new TypeReference<>() {
        });
        assertEquals(total.intValue(), lignes.size());
    }

    @Test
    void detailNote17() throws Exception {
        mvc.perform(get("/notes/17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorie").value("Restaurant"))
                .andExpect(jsonPath("$.montantHt").value(45.00))
                .andExpect(jsonPath("$.libelle").value("Déjeuner client Nexalis"));
    }

    @Test
    void noteInconnueRenvoie404() throws Exception {
        mvc.perform(get("/notes/9999")).andExpect(status().isNotFound());
    }

    @Test
    void creationParApi() throws Exception {
        String corps = mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeId": 3, "date": "2026-05-29", "categorie": "Transport",
                                 "libelle": "Taxi aeroport retour", "montantHt": 42.00}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(corps).get("id").asLong();
        mvc.perform(get("/notes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value(Statut.SOUMISE.name()))
                .andExpect(jsonPath("$.montantHt").value(42.00));
    }

    @Test
    void changementDeStatut() throws Exception {
        mvc.perform(post("/notes/2/statut").param("statut", Statut.VALIDEE.name()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/notes/2"))
                .andExpect(jsonPath("$.statut").value(Statut.VALIDEE.name()));
    }

    @Test
    void filtreParStatut() throws Exception {
        Integer attendues = jdbc.queryForObject(
                "SELECT count(*) FROM notes WHERE statut = ?", Integer.class, Statut.REFUSEE.name());
        String corps = mvc.perform(get("/notes").param("statut", Statut.REFUSEE.name()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        List<Map<String, Object>> lignes = json.readValue(corps, new TypeReference<>() {
        });
        assertEquals(attendues.intValue(), lignes.size());
        assertTrue(lignes.stream().allMatch(l -> Statut.REFUSEE.name().equals(l.get("statut"))));
    }
}
