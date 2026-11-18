package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.service.VatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExportTest extends BaseTest {

    private static final String STATUT_VALIDEE = ExpenseStatus.VALIDEE.name();

    @Autowired
    private ExpenseRepository bdd;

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
    void genererExportMensuel_seulementValidees_DIORITE() throws Exception {
        // Préparation
        List<Long> attendus = bdd.listerNotesDuMois(2026, 4).stream()
                .filter(note -> STATUT_VALIDEE.equals(note.statut()))
                .map(Expense::id)
                .sorted()
                .toList();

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
    void genererExportMensuel_totauxCorrects_ANDESITE() throws Exception {
        // Préparation : TTC de chaque note validée d'avril, indemnités kilométriques sans TVA
        double attendu = 0.0;
        for (Expense note : bdd.listerNotesDuMois(2026, 4)) {
            if (STATUT_VALIDEE.equals(note.statut())) {
                attendu += VatService.calculerTtc(note);
            }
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
