package fr.alderanconseil.notafrais.repository;

import fr.alderanconseil.notafrais.model.Role;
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

    /**
     * Employés rattachés à un RH, triés par nom complet.
     */
    @Query("""
            select e.id as id, concat(e.prenom, ' ', e.nom) as libelle, e.puissanceFiscale as puissanceFiscale
            from EmployeeEntity e
            where e.rhId = :rhId
            order by concat(e.prenom, ' ', e.nom)
            """)
    List<EmployeeSummary> listerEquipe(long rhId);

    /**
     * Identifiants des employés rattachés à un RH.
     */
    @Query("select e.id from EmployeeEntity e where e.rhId = :rhId")
    List<Long> listerIdsEquipe(long rhId);

    /**
     * Nombre d'employés rattachés à un RH.
     */
    long countByRhId(Long rhId);

    /**
     * Identifiant du RH d'un employé, si l'employé existe et a un RH.
     */
    @Query("select e.rhId from EmployeeEntity e where e.id = :employeId")
    Optional<Long> recupererRhId(long employeId);

    /**
     * Nom complet (prénom puis nom) d'un employé, s'il existe.
     */
    @Query("select concat(e.prenom, ' ', e.nom) from EmployeeEntity e where e.id = :employeId")
    Optional<String> recupererNomComplet(long employeId);

    /**
     * Employés dont le compte a le rôle donné, triés par nom complet (par exemple les RH,
     * pour choisir le RH d'un employé).
     */
    @Query("""
            select e.id as id, concat(e.prenom, ' ', e.nom) as libelle, e.puissanceFiscale as puissanceFiscale
            from EmployeeEntity e, AccountEntity c
            where c.employeId = e.id and c.role = :role
            order by concat(e.prenom, ' ', e.nom)
            """)
    List<EmployeeSummary> listerParRole(Role role);
}
