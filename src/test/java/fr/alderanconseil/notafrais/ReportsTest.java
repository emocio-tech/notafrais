package fr.alderanconseil.notafrais;

import tools.jackson.core.type.TypeReference;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.service.ReportService;
import fr.alderanconseil.notafrais.service.VatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportsTest extends BaseTest {

    private static final String STATUT_VALIDEE = ExpenseStatus.VALIDEE.name();

    @Autowired
    private ReportService serviceRapports;

    @Autowired
    private ExpenseRepository bdd;

    @Test
    void calculerRapportMensuel_parEmploye_DIAMOND_ORE() throws Exception {
        // Préparation : TTC des notes validées d'avril par employé, indemnités kilométriques sans TVA
        Map<String, Double> attendu = new TreeMap<>();
        for (Expense note : bdd.listerNotesDuMois(2026, 4)) {
            if (STATUT_VALIDEE.equals(note.statut())) {
                attendu.merge(note.employe(), VatService.calculerTtc(note), Double::sum);
            }
        }
        assertFalse(attendu.isEmpty());

        // Action
        String corps = mvc.perform(get("/rapports/2026/4"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Vérification
        List<Map<String, Object>> lignes = json.readValue(corps, new TypeReference<>() {
        });
        Map<String, Double> obtenu = new TreeMap<>();
        for (Map<String, Object> ligne : lignes) {
            obtenu.put((String) ligne.get("employe"), ((Number) ligne.get("totalTtc")).doubleValue());
        }
        assertEquals(attendu.keySet(), obtenu.keySet());
        for (String employe : attendu.keySet()) {
            assertEquals(attendu.get(employe), obtenu.get(employe), 0.01);
        }
    }

    @Test
    void calculerTotalMensuelEmploye_plusieursNotesValidees_DIAMOND_BLOCK() {
        // Préparation : en mars, Camille Lemoine (employé 1) a deux notes validées,
        // TGV 78,50 € HT et dîner 38,20 € HT, TVA 10 % : 86,35 € + 42,02 € = 128,37 € TTC
        int employeId = 1;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 3);

        // Vérification
        assertEquals(128.37, total, 0.01);
    }

    @Test
    void calculerTotalMensuelEmploye_notesNonValideesIgnorees_CRAFTING_TABLE() {
        // Préparation : en avril, Camille Lemoine (employé 1) a un TGV validé
        // (89,00 € HT, TVA 10 % = 97,90 € TTC) et une note Divers SOUMISE, ignorée
        int employeId = 1;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 4);

        // Vérification
        assertEquals(97.90, total, 0.01);
    }

    @Test
    void calculerTotalMensuelEmploye_indemniteKmSansTva_FURNACE() {
        // Préparation : en mars, Adam Faure (employé 7) a un déjeuner validé
        // (41,60 € HT, TVA 10 % = 45,76 € TTC) et une indemnité kilométrique validée
        // de 52,40 €, sans TVA : 45,76 € + 52,40 € = 98,16 €
        int employeId = 7;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 3);

        // Vérification
        assertEquals(98.16, total, 0.01);
    }

    @Test
    void calculerTotalMensuelEmploye_aucuneNoteValidee_ICE() {
        // Préparation : en avril, Nathan Girard (employé 3) n'a que des notes SOUMISE
        int employeId = 3;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 4);

        // Vérification
        assertEquals(0.0, total, 0.001);
    }

    @Test
    void calculerTotalMensuelEmploye_aucuneNoteSurLeMois_SNOW_BLOCK() {
        // Préparation : le seed s'arrête en mai 2026, aucune note en juin
        int employeId = 1;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 6);

        // Vérification
        assertEquals(0.0, total, 0.001);
    }

    @Test
    void calculerTotalMensuelEmploye_employeInconnu_CLAY() {
        // Préparation
        int idInconnu = 9999;

        // Action et vérification
        assertThrows(ExpenseNotFoundException.class,
                () -> serviceRapports.calculerTotalMensuelEmploye(idInconnu, 2026, 4));
    }
}
