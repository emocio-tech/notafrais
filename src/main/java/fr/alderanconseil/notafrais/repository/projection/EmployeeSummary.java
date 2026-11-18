package fr.alderanconseil.notafrais.repository.projection;

/**
 * Projection Spring Data d'un employé pour les listes de choix : identifiant,
 * nom complet et puissance fiscale du véhicule.
 */
public interface EmployeeSummary {

    Long getId();

    /** Nom complet : prénom puis nom. */
    String getLibelle();

    /** Puissance fiscale (CV) du véhicule personnel, {@code null} si aucun véhicule n'est déclaré. */
    Integer getPuissanceFiscale();
}
