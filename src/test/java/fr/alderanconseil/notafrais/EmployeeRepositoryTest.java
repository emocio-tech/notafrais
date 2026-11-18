package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Requêtes de {@link EmployeeRepository} sur les données de démonstration (migration V2).
 */
class EmployeeRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    @Test
    void recupererPuissanceFiscale_vehiculeDeclare() {
        // Préparation : Nathan Girard (employé 3) a un véhicule de 9 CV
        long employeId = 3;

        // Action
        Optional<Integer> puissance = repository.recupererPuissanceFiscale(employeId);

        // Vérification
        assertEquals(Optional.of(9), puissance);
    }

    @Test
    void recupererPuissanceFiscale_sansVehicule() {
        // Préparation : Manon Roy (employé 6) n'a pas de véhicule déclaré
        long employeId = 6;

        // Action
        Optional<Integer> puissance = repository.recupererPuissanceFiscale(employeId);

        // Vérification
        assertTrue(puissance.isEmpty());
    }

    @Test
    void recupererPuissanceFiscale_employeInconnu() {
        // Préparation
        long idInconnu = 9999;

        // Action
        Optional<Integer> puissance = repository.recupererPuissanceFiscale(idInconnu);

        // Vérification
        assertTrue(puissance.isEmpty());
    }

    @Test
    void existsById_employeConnuOuInconnu() {
        // Action et vérification : 8 employés en démonstration
        assertTrue(repository.existsById(8L));
        assertFalse(repository.existsById(9999L));
    }

    @Test
    void listerEmployes_triParNomComplet() {
        // Préparation : tri binaire sur « prénom nom », comme l'ORDER BY SQLite d'origine :
        // « é » est classé après les lettres sans accent, donc Lucas avant Léa
        List<String> attendus = List.of("Adam Faure", "Camille Lemoine", "Chloé Perrin", "Hugo Marchand",
                "Lucas Berger", "Léa Fontaine", "Manon Roy", "Nathan Girard");

        // Action
        List<Map<String, Object>> employes = repository.listerEmployes();

        // Vérification
        assertEquals(attendus, employes.stream().map(employe -> employe.get("libelle")).toList());
    }

    @Test
    void listerEmployes_clesDuFormulaire() {
        // Préparation : Manon Roy (employé 6) n'a pas de véhicule, Nathan Girard (employé 3) a 9 CV

        // Action
        List<Map<String, Object>> employes = repository.listerEmployes();

        // Vérification : clé puissance_fiscale présente même nulle, map modifiable
        Map<String, Object> manon = employes.stream().filter(e -> "Manon Roy".equals(e.get("libelle")))
                .findFirst().orElseThrow();
        Map<String, Object> nathan = employes.stream().filter(e -> "Nathan Girard".equals(e.get("libelle")))
                .findFirst().orElseThrow();
        assertEquals(6L, manon.get("id"));
        assertTrue(manon.containsKey("puissance_fiscale"));
        assertNull(manon.get("puissance_fiscale"));
        assertEquals(9, nathan.get("puissance_fiscale"));
        nathan.put("tauxKm", 0.697);
        assertEquals(0.697, nathan.get("tauxKm"));
    }
}
