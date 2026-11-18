package fr.alderanconseil.notafrais;

import tools.jackson.core.type.TypeReference;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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
class RetraitTest extends BaseTest {

    @Autowired
    private ExpenseRepository bdd;

    /** Crée une note au statut SOUMISE via l'API et renvoie son id. */
    private long creerNoteSoumise() throws Exception {
        String corps = mvc.perform(post("/notes").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(noteTransport())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(corps).get("id").asLong();
    }

    private String statutEnBase(long id) {
        return bdd.findById(id).orElseThrow().getStatut();
    }

    @Test
    void retirerNote_noteSoumise_PUMPKIN() throws Exception {
        // Préparation
        long id = creerNoteSoumise();

        // Action
        int code = mvc.perform(post("/notes/" + id + "/retrait"))
                .andReturn().getResponse().getStatus();

        // Vérification
        assertTrue(code == 200 || (code >= 300 && code < 400),
                "le retrait d'une note soumise doit réussir (200 ou redirection), reçu " + code);
        assertEquals("RETIREE", statutEnBase(id));
    }

    @Test
    void retirerNote_noteValidee_NETHERRACK() throws Exception {
        // Préparation
        // La note 1 du seed est au statut VALIDEE.

        // Action
        int code = mvc.perform(post("/notes/1/retrait"))
                .andReturn().getResponse().getStatus();

        // Vérification
        assertEquals(409, code, "retirer une note validée doit être refusé (409)");
        assertEquals("VALIDEE", statutEnBase(1), "le statut d'une note validée ne doit pas changer");
    }

    @Test
    void retirerNote_resteConsultable_SOUL_SAND() throws Exception {
        // Préparation
        long id = creerNoteSoumise();

        // Action
        mvc.perform(post("/notes/" + id + "/retrait"));

        // Vérification
        mvc.perform(get("/notes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("RETIREE"));
    }

    @Test
    void retirerNote_horsFileValidation_GLOWSTONE() throws Exception {
        // Préparation
        long id = creerNoteSoumise();
        mvc.perform(post("/notes/" + id + "/retrait"));

        // Action
        String corps = mvc.perform(get("/notes").param("status", "SOUMISE"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        List<Map<String, Object>> aTraiter = json.readValue(corps, new TypeReference<>() {
        });
        assertTrue(aTraiter.stream().noneMatch(l -> ((Number) l.get("id")).longValue() == id),
                "une note retirée ne doit plus figurer dans la file des notes à traiter");
    }
}
