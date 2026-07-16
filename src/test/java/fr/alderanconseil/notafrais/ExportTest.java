package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.modeles.Statut;
import fr.alderanconseil.notafrais.services.ServiceTva;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExportTest extends BaseTest {

    private static final String STATUT_VALIDEE = Statut.VALIDEE.name();

    private List<String[]> lignesCsv(String csv) {
        List<String[]> lignes = new ArrayList<>();
        String[] toutes = csv.strip().split("\n");
        for (int i = 1; i < toutes.length; i++) {
            lignes.add(toutes[i].split(";"));
        }
        return lignes;
    }

    private String csvAvril() throws Exception {
        return mvc.perform(get("/export/2026/4"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void genererExportMensuel_seulementValidees() throws Exception {
        // Préparation
        List<Long> attendus = jdbc.queryForList(
                "SELECT id FROM notes WHERE date_note LIKE '2026-04%' AND statut = ? ORDER BY id",
                Long.class, STATUT_VALIDEE);

        // Action
        List<Long> obtenus = new ArrayList<>();
        for (String[] col : lignesCsv(csvAvril())) {
            obtenus.add(Long.parseLong(col[0]));
        }
        obtenus.sort(Long::compareTo);

        // Vérification
        assertEquals(attendus, obtenus);
    }

    @Test
    void genererExportMensuel_totauxCorrects() throws Exception {
        // Préparation
        double attendu = 0.0;
        List<Map<String, Object>> validees = jdbc.queryForList(
                "SELECT categorie, montant_ht FROM notes WHERE date_note LIKE '2026-04%' AND statut = ?",
                STATUT_VALIDEE);
        for (Map<String, Object> note : validees) {
            attendu += ServiceTva.calculerTtc(((Number) note.get("montant_ht")).doubleValue(),
                    (String) note.get("categorie"));
        }
        assertTrue(attendu > 0.0);

        // Action
        double totalCsv = 0.0;
        for (String[] col : lignesCsv(csvAvril())) {
            totalCsv += Double.parseDouble(col[7]);
        }

        // Vérification
        assertEquals(attendu, totalCsv, 0.01);
    }
}
