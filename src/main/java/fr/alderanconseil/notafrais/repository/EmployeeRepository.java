package fr.alderanconseil.notafrais.repository;

import fr.alderanconseil.notafrais.model.entity.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
     * Employés triés par nom complet (prénom puis nom).
     */
    @Query("select e from EmployeeEntity e order by concat(e.prenom, ' ', e.nom)")
    List<EmployeeEntity> listerParNomComplet();

    /**
     * Liste l'identifiant, le nom complet ({@code libelle}) et la puissance fiscale
     * ({@code puissance_fiscale}, éventuellement nulle) des employés, pour les formulaires.
     * Les maps renvoyées sont modifiables.
     */
    default List<Map<String, Object>> listerEmployes() {
        List<Map<String, Object>> employes = new ArrayList<>();
        for (EmployeeEntity employe : listerParNomComplet()) {
            Map<String, Object> ligne = new LinkedHashMap<>();
            ligne.put("id", employe.getId());
            ligne.put("libelle", employe.getNomComplet());
            ligne.put("puissance_fiscale", employe.getPuissanceFiscale());
            employes.add(ligne);
        }
        return employes;
    }
}
