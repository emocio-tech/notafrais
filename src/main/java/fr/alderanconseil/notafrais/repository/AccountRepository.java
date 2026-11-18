package fr.alderanconseil.notafrais.repository;

import fr.alderanconseil.notafrais.model.entity.AccountEntity;
import fr.alderanconseil.notafrais.repository.projection.AccountSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux comptes de connexion (table {@code comptes}).
 */
public interface AccountRepository extends JpaRepository<AccountEntity, Long> {

    Optional<AccountEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<AccountEntity> findByEmployeId(Long employeId);

    /**
     * Comptes triés par email, avec le nom de l'employé lié et celui de son RH.
     */
    @Query("""
            select c.id as id, c.email as email, c.role as role, c.employeId as employeId,
                   concat(e.prenom, ' ', e.nom) as employeNom,
                   e.rhId as rhId, concat(r.prenom, ' ', r.nom) as rhNom
            from AccountEntity c
            left join EmployeeEntity e on e.id = c.employeId
            left join EmployeeEntity r on r.id = e.rhId
            order by c.email
            """)
    List<AccountSummary> listerComptes();
}
