package fr.alderanconseil.notafrais.config;

import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Crée et peuple la base SQLite au premier lancement, à partir de scripts/seed.sql,
 * ou met à niveau le schéma d'une base existante.
 */
@Component
public class DatabaseInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final ExpenseRepository bdd;

    public DatabaseInitializer(ExpenseRepository bdd) {
        this.bdd = bdd;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (bdd.baseInitialisee()) {
            bdd.migrerSchema();
            return;
        }
        LOG.info("Base vide, initialisation depuis scripts/seed.sql");
        String script = Files.readString(Path.of("scripts", "seed.sql"), StandardCharsets.UTF_8);
        for (String morceau : script.split(";\\s*\\n")) {
            String sql = Arrays.stream(morceau.split("\n"))
                    .filter(ligne -> !ligne.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"))
                    .trim();
            if (!sql.isEmpty()) {
                bdd.executerInstruction(sql);
            }
        }
        LOG.info("Base initialisée");
    }
}
