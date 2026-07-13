package fr.alderanconseil.notafrais;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Spécification exécutable du retrait d'une note (TP « Une feature, trois modes »).
 *
 * <p>Aucune implémentation n'accompagne ce fichier : la route, la valeur de statut
 * « RETIREE » et le bouton sont à écrire. Retirer l'annotation {@link Disabled} pour
 * activer les 4 tests ; ils doivent alors échouer pour la bonne raison (route absente),
 * puis passer une fois la feature implémentée.
 */
@Disabled("Spécification à implémenter — retirer cette annotation pour activer")
class RetraitTest extends BaseDeTest {

    /** Crée une note au statut SOUMISE via l'API et renvoie son id. */
    private long creerNoteSoumise() throws Exception {
        String corps = mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeId": 1, "date": "2026-05-12", "categorie": "Transport",
                                 "libelle": "Trajet mission retrait", "montantHt": 30.00}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(corps).get("id").asLong();
    }

    private String statutEnBase(long id) {
        return jdbc.queryForObject("SELECT statut FROM notes WHERE id = ?", String.class, id);
    }

    @Test
    void retraitNoteSoumise() throws Exception {
        long id = creerNoteSoumise();

        int code = mvc.perform(post("/notes/" + id + "/retrait"))
                .andReturn().getResponse().getStatus();

        assertTrue(code == 200 || (code >= 300 && code < 400),
                "le retrait d'une note soumise doit réussir (200 ou redirection), reçu " + code);
        assertEquals("RETIREE", statutEnBase(id));
    }

    @Test
    void retraitNoteValideeRefuse() throws Exception {
        // La note 1 du seed est au statut VALIDEE.
        int code = mvc.perform(post("/notes/1/retrait"))
                .andReturn().getResponse().getStatus();

        assertEquals(409, code, "retirer une note validée doit être refusé (409)");
        assertEquals("VALIDEE", statutEnBase(1), "le statut d'une note validée ne doit pas changer");
    }

    @Test
    void noteRetireeResteConsultable() throws Exception {
        long id = creerNoteSoumise();
        mvc.perform(post("/notes/" + id + "/retrait"));

        mvc.perform(get("/notes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("RETIREE"));
    }

    @Test
    void noteRetireeHorsFileValidation() throws Exception {
        long id = creerNoteSoumise();
        mvc.perform(post("/notes/" + id + "/retrait"));

        String corps = mvc.perform(get("/notes").param("statut", "SOUMISE"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        List<Map<String, Object>> aTraiter = json.readValue(corps, new TypeReference<>() {
        });

        assertTrue(aTraiter.stream().noneMatch(l -> ((Number) l.get("id")).longValue() == id),
                "une note retirée ne doit plus figurer dans la file des notes à traiter");
    }
}
