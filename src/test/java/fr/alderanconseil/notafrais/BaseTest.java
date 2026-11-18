package fr.alderanconseil.notafrais;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Socle commun des tests : base SQLite jetable dans un dossier temporaire,
 * peuplée depuis scripts/seed.sql au démarrage du contexte, plus quelques
 * fabriques de données de test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class BaseTest {

    @TempDir
    static Path dossierTemporaire;

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    protected final ObjectMapper json = new ObjectMapper();

    @DynamicPropertySource
    static void proprietesDeTest(DynamicPropertyRegistry registre) {
        registre.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + dossierTemporaire.resolve("notafrais-test.db"));
    }

    /**
     * Identifiant d'un employé représentatif présent dans le jeu de données.
     */
    protected long employeType() {
        return 1L;
    }

    /**
     * Charge utile d'une note de restaurant sous le plafond de remboursement.
     */
    protected Map<String, Object> noteRestaurant() {
        Map<String, Object> note = new LinkedHashMap<>();
        note.put("employeId", employeType());
        note.put("date", "2026-05-12");
        note.put("categorie", "Restaurant");
        note.put("libelle", "Déjeuner client");
        note.put("montantHt", 20.00);
        return note;
    }

    /**
     * Charge utile d'une note de transport.
     */
    protected Map<String, Object> noteTransport() {
        Map<String, Object> note = new LinkedHashMap<>();
        note.put("employeId", 3L);
        note.put("date", "2026-05-29");
        note.put("categorie", "Transport");
        note.put("libelle", "Taxi aeroport retour");
        note.put("montantHt", 42.00);
        return note;
    }

    /**
     * Charge utile d'un déplacement en voiture personnelle (indemnité kilométrique) :
     * pas de montant, une distance. L'employé type a un véhicule de 5 CV.
     */
    protected Map<String, Object> noteDeplacementVoiture(double distanceKm) {
        Map<String, Object> note = new LinkedHashMap<>();
        note.put("employeId", employeType());
        note.put("date", "2026-05-15");
        note.put("categorie", "Transport");
        note.put("libelle", "Visite client Massy en voiture");
        note.put("distanceKm", distanceKm);
        return note;
    }
}
