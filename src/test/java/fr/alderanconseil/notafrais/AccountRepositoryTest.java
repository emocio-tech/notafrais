package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.model.entity.AccountEntity;
import fr.alderanconseil.notafrais.repository.AccountRepository;
import fr.alderanconseil.notafrais.repository.projection.AccountSummary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Requêtes de {@link AccountRepository} sur les comptes de démonstration (migration V3).
 */
class AccountRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private AccountRepository repository;

    @Test
    void findByEmail_compteRh() {
        // Préparation : Hugo Marchand est RH, lié à la fiche 2
        String email = "hugo.marchand@alderan-conseil.fr";

        // Action
        AccountEntity compte = repository.findByEmail(email).orElseThrow();

        // Vérification
        assertEquals(Role.ROLE_RH, compte.getRole());
        assertEquals(2L, compte.getEmployeId());
        assertTrue(compte.getMotDePasse().startsWith("{bcrypt}"));
    }

    @Test
    void findByEmail_inconnu() {
        // Action et vérification
        assertTrue(repository.findByEmail("inconnu@alderan-conseil.fr").isEmpty());
    }

    @Test
    void listerComptes_employeEtRh() {
        // Préparation : 10 comptes de démonstration ; Hugo Marchand est rattaché à Léa Fontaine

        // Action
        List<AccountSummary> comptes = repository.listerComptes();

        // Vérification
        assertEquals(10, comptes.size());
        AccountSummary hugo = comptes.stream()
                .filter(c -> c.getEmail().equals("hugo.marchand@alderan-conseil.fr")).findFirst().orElseThrow();
        assertEquals("Hugo Marchand", hugo.getEmployeNom());
        assertEquals(4L, hugo.getRhId());
        assertEquals("Léa Fontaine", hugo.getRhNom());
    }

    @Test
    void listerComptes_compteSansFiche() {
        // Action
        AccountSummary admin = repository.listerComptes().stream()
                .filter(c -> c.getEmail().equals("admin@alderan-conseil.fr")).findFirst().orElseThrow();

        // Vérification
        assertEquals(Role.ROLE_ADMIN, admin.getRole());
        assertNull(admin.getEmployeId());
        assertNull(admin.getEmployeNom());
        assertNull(admin.getRhNom());
    }

    @Test
    void findByEmployeId_ficheLiee() {
        // Action et vérification
        assertEquals("camille.lemoine@alderan-conseil.fr", repository.findByEmployeId(1L).orElseThrow().getEmail());
    }
}
