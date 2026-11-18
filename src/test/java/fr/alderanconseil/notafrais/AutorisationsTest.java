package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import tools.jackson.core.type.TypeReference;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Règles d'accès par rôle. Rattachements de démonstration : Hugo Marchand (RH, employé 2)
 * valide les notes de 1, 3, 4, 5 et 7 ; Léa Fontaine (RH, employé 4) celles de 2, 6 et 8.
 */
class AutorisationsTest extends BaseTest {

    /** Équipe de Hugo Marchand. */
    private static final Set<Long> EQUIPE_HUGO = Set.of(1L, 3L, 4L, 5L, 7L);

    @Autowired
    private ExpenseRepository bdd;

    private List<Map<String, Object>> lire(String corps) {
        return json.readValue(corps, new TypeReference<>() {
        });
    }

    private String statutEnBase(long noteId) {
        return bdd.recupererNote(noteId).orElseThrow().statut();
    }

    // ---------- Employé ----------

    @Test
    void listerNotes_employe_seulementSesNotes() throws Exception {
        // Préparation : Camille Lemoine (employé 1) a les notes 1, 6, 16, 24, 32 et 40
        int attendues = bdd.listerNotes(1L, null, null).size();

        // Action
        String corps = mvcEn(CAMILLE).perform(get("/notes"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        List<Map<String, Object>> notes = lire(corps);
        assertEquals(attendues, notes.size());
        assertTrue(notes.stream().allMatch(n -> ((Number) n.get("employeId")).longValue() == 1L));
    }

    @Test
    void listerNotes_employeVueToutes_403() throws Exception {
        // Action et vérification
        mvcEn(CAMILLE).perform(get("/notes").param("vue", "toutes"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").value(containsString("administrateur")));
    }

    @Test
    void recupererNote_employeNoteDUnAutre_403() throws Exception {
        // Préparation : la note 2 est à Hugo Marchand
        long noteId = 2;

        // Action et vérification
        mvcEn(CAMILLE).perform(get("/notes/" + noteId))
                .andExpect(status().isForbidden());
    }

    @Test
    void enregistrerNote_employePourUnAutre_403() throws Exception {
        // Préparation : Camille Lemoine tente de saisir une note pour Nathan Girard (employé 3)
        Map<String, Object> note = noteTransport();
        note.put("employeId", 3L);

        // Action et vérification
        mvcEn(CAMILLE).perform(post("/notes").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(note)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").value("Vous ne pouvez saisir que vos propres notes de frais."));
    }

    @Test
    void enregistrerNote_employeSansEmployeId_pourLuiMeme() throws Exception {
        // Préparation : l'auteur est déduit du compte connecté
        Map<String, Object> note = noteRestaurant();
        note.remove("employeId");

        // Action
        String corps = mvcEn(CAMILLE).perform(post("/notes").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(note)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Vérification
        long id = json.readTree(corps).get("id").asLong();
        assertEquals(1L, bdd.recupererNote(id).orElseThrow().employeId());
        assertEquals(ExpenseStatus.SOUMISE.name(), statutEnBase(id));
    }

    @Test
    void changerStatutNote_employeSaPropreNote_403() throws Exception {
        // Préparation : la note 24 de Camille Lemoine est SOUMISE
        long noteId = 24;

        // Action
        mvcEn(CAMILLE).perform(post("/notes/" + noteId + "/statut").param("statut", "VALIDEE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").value(containsString("Hugo Marchand")));

        // Vérification
        assertEquals(ExpenseStatus.SOUMISE.name(), statutEnBase(noteId));
    }

    @Test
    void calculerRapportMensuel_employe_403() throws Exception {
        // Action et vérification
        mvcEn(CAMILLE).perform(get("/rapports/2026/3"))
                .andExpect(status().isForbidden());
    }

    @Test
    void calculerIndemniteEmploye_employePourUnAutre_403() throws Exception {
        // Action et vérification
        mvcEn(CAMILLE).perform(get("/indemnites-km").param("employeId", "3").param("distanceKm", "100"))
                .andExpect(status().isForbidden());
    }

    @Test
    void formulaireNouvelle_employe_sansChoixDeLEmploye() throws Exception {
        // Action
        String page = mvcEn(CAMILLE).perform(get("/notes/nouvelle").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification : la note est la sienne, transmise à son RH
        assertFalse(page.contains("<select name=\"employeId\""));
        assertTrue(page.contains("Camille Lemoine"));
        assertTrue(page.contains("Hugo Marchand, votre RH"));
    }

    // ---------- RH ----------

    @Test
    void listerNotes_rhVueEquipe_seulementSonEquipe() throws Exception {
        // Action
        String corps = mvcEn(HUGO_RH).perform(get("/notes").param("vue", "equipe"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification : ni ses propres notes (2), ni celles de l'équipe de Léa Fontaine
        List<Map<String, Object>> notes = lire(corps);
        assertFalse(notes.isEmpty());
        assertTrue(notes.stream().allMatch(n -> EQUIPE_HUGO.contains(((Number) n.get("employeId")).longValue())));
    }

    @Test
    void changerStatutNote_rhNoteDeSonEquipe() throws Exception {
        // Préparation : la note 17 de Nathan Girard (équipe de Hugo Marchand) est SOUMISE
        long noteId = 17;

        // Action
        mvcEn(HUGO_RH).perform(post("/notes/" + noteId + "/statut").param("statut", "VALIDEE"))
                .andExpect(status().is3xxRedirection());

        // Vérification
        assertEquals(ExpenseStatus.VALIDEE.name(), statutEnBase(noteId));
    }

    @Test
    void changerStatutNote_rhSaPropreNote_403() throws Exception {
        // Préparation : la note 10 de Hugo Marchand est VALIDEE (par son RH)
        long noteId = 10;

        // Action
        mvcEn(HUGO_RH).perform(post("/notes/" + noteId + "/statut").param("statut", "REFUSEE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").value(
                        "Un RH ne peut pas valider ses propres notes de frais : elles sont validées par son RH (Léa Fontaine)."));

        // Vérification
        assertEquals(ExpenseStatus.VALIDEE.name(), statutEnBase(noteId));
    }

    @Test
    void changerStatutNote_rhHorsDeSonEquipe_403() throws Exception {
        // Préparation : la note 7 de Manon Roy relève de Léa Fontaine
        long noteId = 7;

        // Action
        mvcEn(HUGO_RH).perform(post("/notes/" + noteId + "/statut").param("statut", "VALIDEE"))
                .andExpect(status().isForbidden());

        // Vérification
        assertEquals(ExpenseStatus.SOUMISE.name(), statutEnBase(noteId));
    }

    @Test
    void changerStatutNote_noteDUnRhValideeParSonRh() throws Exception {
        // Préparation : la note 2 de Hugo Marchand (RH) est SOUMISE ; son RH est Léa Fontaine
        long noteId = 2;

        // Action
        mvcEn(LEA_RH).perform(post("/notes/" + noteId + "/statut").param("statut", "VALIDEE"))
                .andExpect(status().is3xxRedirection());

        // Vérification
        assertEquals(ExpenseStatus.VALIDEE.name(), statutEnBase(noteId));
    }

    @Test
    void recupererNote_rhHorsDeSonEquipe_403() throws Exception {
        // Action et vérification : note 7 de Manon Roy, équipe de Léa Fontaine
        mvcEn(HUGO_RH).perform(get("/notes/7"))
                .andExpect(status().isForbidden());
    }

    @Test
    void detail_rhSaPropreNote_sansBoutonDeDecision() throws Exception {
        // Action
        String page = mvcEn(HUGO_RH).perform(get("/notes/10").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        assertFalse(page.contains("Valider la note"));
        assertTrue(page.contains("Un RH ne peut pas valider ses propres notes de frais"));
    }

    @Test
    void detail_rhNoteDeSonEquipe_boutonsDeDecision() throws Exception {
        // Préparation : la note 26 de Nathan Girard (équipe de Hugo Marchand) est SOUMISE

        // Action et vérification
        mvcEn(HUGO_RH).perform(get("/notes/26").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Valider la note")))
                .andExpect(content().string(containsString("Refuser la note")));
    }

    @Test
    void calculerRapportMensuel_rh_seulementSonEquipe() throws Exception {
        // Préparation : en mars, notes validées de l'équipe de Hugo Marchand : Adam Faure,
        // Camille Lemoine, Léa Fontaine et Nathan Girard ; ni lui-même ni l'équipe de Léa Fontaine
        List<String> attendus = List.of("Adam Faure", "Camille Lemoine", "Léa Fontaine", "Nathan Girard");

        // Action
        String corps = mvcEn(HUGO_RH).perform(get("/rapports/2026/3"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        assertEquals(attendus, lire(corps).stream().map(l -> l.get("employe")).toList());
    }

    @Test
    void rapport_pageHtmlRh_perimetreDeLEquipe() throws Exception {
        // Action et vérification
        mvcEn(HUGO_RH).perform(get("/rapports/2026/3").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("des employés de votre équipe")))
                .andExpect(content().string(not(containsString("Hugo Marchand</td>"))));
    }

    @Test
    void genererExportMensuel_rh_seulementSonEquipe() throws Exception {
        // Action
        String csv = mvcEn(HUGO_RH).perform(get("/export/2026/3"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification : ni sa note 10, ni la note 14 de Manon Roy (équipe de Léa Fontaine)
        assertFalse(csv.lines().anyMatch(l -> l.startsWith("10;") || l.startsWith("14;")));
        assertTrue(csv.lines().anyMatch(l -> l.startsWith("15;")));
    }

    @Test
    void navigation_rh_lienAValider() throws Exception {
        // Action et vérification
        mvcEn(HUGO_RH).perform(get("/notes").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("À valider")))
                .andExpect(content().string(not(containsString("/admin/comptes"))));
    }

    // ---------- Administrateur ----------

    @Test
    void changerStatutNote_admin_toutesLesNotes() throws Exception {
        // Préparation : la note 13 de Lucas Berger est SOUMISE
        long noteId = 13;

        // Action
        mvc.perform(post("/notes/" + noteId + "/statut").param("statut", "REFUSEE"))
                .andExpect(status().is3xxRedirection());

        // Vérification
        assertEquals(ExpenseStatus.REFUSEE.name(), statutEnBase(noteId));
    }
}
