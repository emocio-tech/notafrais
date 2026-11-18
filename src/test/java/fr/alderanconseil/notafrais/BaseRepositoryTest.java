package fr.alderanconseil.notafrais;

import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.file.Path;

/**
 * Socle des tests de repositories : tranche JPA seule ({@code @DataJpaTest}, sans web
 * ni services) sur une base SQLite jetable dans un dossier temporaire, créée et peuplée
 * par les migrations Flyway. Chaque test s'exécute dans une transaction annulée à la fin :
 * il peut modifier les données sans gêner les autres.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class BaseRepositoryTest {

    @TempDir
    static Path dossierTemporaire;

    @Autowired
    protected TestEntityManager em;

    @DynamicPropertySource
    static void proprietesDeTest(DynamicPropertyRegistry registre) {
        registre.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + dossierTemporaire.resolve("notafrais-repository-test.db"));
    }

    /**
     * Écrit en base les modifications en attente et vide le contexte de persistance :
     * les lectures suivantes repartent de la base, comme hors transaction.
     */
    protected void ecrireEtOublier() {
        em.flush();
        em.clear();
    }
}
