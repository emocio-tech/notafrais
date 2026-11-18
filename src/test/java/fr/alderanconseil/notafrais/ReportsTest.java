package fr.alderanconseil.notafrais;

import com.fasterxml.jackson.core.type.TypeReference;
import fr.alderanconseil.notafrais.erreurs.NoteIntrouvable;
import fr.alderanconseil.notafrais.modeles.Statut;
import fr.alderanconseil.notafrais.services.ServiceRapports;
import fr.alderanconseil.notafrais.services.ServiceTva;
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

    private static final String STATUT_VALIDEE = Statut.VALIDEE.name();

    @Autowired
    private ServiceRapports serviceRapports;

    @Test
    void calculerRapportMensuel_parEmploye() throws Exception {
        // Préparation
        Map<String, Double> attendu = new TreeMap<>();
        List<Map<String, Object>> validees = jdbc.queryForList(
                "SELECT e.prenom || ' ' || e.nom AS employe, n.categorie, n.montant_ht "
                        + "FROM notes n JOIN employes e ON e.id = n.employe_id "
                        + "WHERE n.date_note LIKE '2026-04%' AND n.statut = ?",
                STATUT_VALIDEE);
        for (Map<String, Object> note : validees) {
            double ttc = ServiceTva.calculerTtc(((Number) note.get("montant_ht")).doubleValue(),
                    (String) note.get("categorie"));
            attendu.merge((String) note.get("employe"), ttc, Double::sum);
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
    void calculerTotalMensuelEmploye_plusieursNotesValidees_0000261118001T() {
        // Préparation : en mars, Camille Lemoine (employé 1) a deux notes validées,
        // TGV 78,50 € HT et dîner 38,20 € HT, TVA 10 % : 86,35 € + 42,02 € = 128,37 € TTC
        int employeId = 1;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 3);

        // Vérification
        assertEquals(128.37, total, 0.01);
    }

    @Test
    void calculerTotalMensuelEmploye_notesNonValideesIgnorees_0000261118002T() {
        // Préparation : en avril, Camille Lemoine (employé 1) a un TGV validé
        // (89,00 € HT, TVA 10 % = 97,90 € TTC) et une note Divers SOUMISE, ignorée
        int employeId = 1;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 4);

        // Vérification
        assertEquals(97.90, total, 0.01);
    }

    @Test
    void calculerTotalMensuelEmploye_indemniteKmSansTva_0000261118003T() {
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
    void calculerTotalMensuelEmploye_aucuneNoteValidee_0000261118004T() {
        // Préparation : en avril, Nathan Girard (employé 3) n'a que des notes SOUMISE
        int employeId = 3;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 4);

        // Vérification
        assertEquals(0.0, total, 0.001);
    }

    @Test
    void calculerTotalMensuelEmploye_aucuneNoteSurLeMois_0000261118005T() {
        // Préparation : le seed s'arrête en mai 2026, aucune note en juin
        int employeId = 1;

        // Action
        double total = serviceRapports.calculerTotalMensuelEmploye(employeId, 2026, 6);

        // Vérification
        assertEquals(0.0, total, 0.001);
    }

    @Test
    void calculerTotalMensuelEmploye_employeInconnu_0000261118006T() {
        // Préparation
        int idInconnu = 9999;

        // Action et vérification
        assertThrows(NoteIntrouvable.class,
                () -> serviceRapports.calculerTotalMensuelEmploye(idInconnu, 2026, 4));
    }
}
