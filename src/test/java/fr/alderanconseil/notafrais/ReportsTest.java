package fr.alderanconseil.notafrais;

import com.fasterxml.jackson.core.type.TypeReference;
import fr.alderanconseil.notafrais.modeles.Statut;
import fr.alderanconseil.notafrais.services.ServiceTva;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportsTest extends BaseTest {

    private static final String STATUT_VALIDEE = Statut.VALIDEE.name();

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
}
