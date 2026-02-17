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

/**
 * Socle commun des tests d'intégration : base SQLite jetable dans un dossier
 * temporaire, peuplée depuis scripts/seed.sql au démarrage du contexte.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class BaseDeTest {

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
}
