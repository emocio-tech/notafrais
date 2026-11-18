package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import fr.alderanconseil.notafrais.repository.projection.EmployeeSummary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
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
        List<EmployeeSummary> employes = repository.listerEmployes();

        // Vérification
        assertEquals(attendus, employes.stream().map(EmployeeSummary::getLibelle).toList());
    }

    @Test
    void listerEmployes_puissanceFiscaleEventuellementNulle() {
        // Préparation : Manon Roy (employé 6) n'a pas de véhicule, Nathan Girard (employé 3) a 9 CV

        // Action
        List<EmployeeSummary> employes = repository.listerEmployes();

        // Vérification
        EmployeeSummary manon = employes.stream().filter(e -> "Manon Roy".equals(e.getLibelle()))
                .findFirst().orElseThrow();
        EmployeeSummary nathan = employes.stream().filter(e -> "Nathan Girard".equals(e.getLibelle()))
                .findFirst().orElseThrow();
        assertEquals(6L, manon.getId());
        assertNull(manon.getPuissanceFiscale());
        assertEquals(3L, nathan.getId());
        assertEquals(9, nathan.getPuissanceFiscale());
    }
}
