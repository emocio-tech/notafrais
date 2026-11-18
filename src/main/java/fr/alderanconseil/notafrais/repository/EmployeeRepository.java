package fr.alderanconseil.notafrais.repository;

import fr.alderanconseil.notafrais.model.entity.EmployeeEntity;
import fr.alderanconseil.notafrais.repository.projection.EmployeeSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux employés (table {@code employes}).
 */
public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {

    /**
     * Récupère la puissance fiscale (CV) du véhicule d'un employé, si elle est renseignée.
     */
    @Query("select e.puissanceFiscale from EmployeeEntity e where e.id = :employeId")
    Optional<Integer> recupererPuissanceFiscale(long employeId);

    /**
     * Liste l'identifiant, le nom complet et la puissance fiscale (éventuellement nulle)
     * des employés, triés par nom complet, pour les formulaires.
     */
    @Query("""
            select e.id as id, concat(e.prenom, ' ', e.nom) as libelle, e.puissanceFiscale as puissanceFiscale
            from EmployeeEntity e
            order by concat(e.prenom, ' ', e.nom)
            """)
    List<EmployeeSummary> listerEmployes();
}
