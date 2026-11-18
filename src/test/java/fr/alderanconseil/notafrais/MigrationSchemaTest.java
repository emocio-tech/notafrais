package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MigrationSchemaTest extends BaseTest {

    @Autowired
    private ExpenseRepository bdd;

    private int colonnes(String table, String colonne) {
        return jdbc.queryForObject("SELECT count(*) FROM pragma_table_info(?) WHERE name = ?",
                Integer.class, table, colonne);
    }

    @Test
    void migrerSchema_ajouteLesColonnesManquantes_GOLD_ORE() {
        // Préparation : base créée avant l'arrivée des indemnités kilométriques
        jdbc.execute("ALTER TABLE employes DROP COLUMN puissance_fiscale");
        jdbc.execute("ALTER TABLE notes DROP COLUMN distance_km");

        // Action : deux fois, la migration doit être sans effet la seconde fois
        bdd.migrerSchema();
        bdd.migrerSchema();

        // Vérification
        assertEquals(1, colonnes("employes", "puissance_fiscale"));
        assertEquals(1, colonnes("notes", "distance_km"));
    }
}
