package fr.alderanconseil.notafrais.dto;

/**
 * Employé proposé dans le formulaire de saisie, avec le barème kilométrique applicable
 * à son véhicule. Les champs du barème sont {@code null} si aucun véhicule n'est déclaré.
 *
 * @param libelle          nom complet de l'employé
 * @param puissanceFiscale puissance fiscale déclarée (CV)
 * @param puissanceRetenue puissance fiscale utilisée pour le barème (CV)
 * @param tauxKm           taux du barème en euros par km
 */
public record EmployeeFormDto(Long id, String libelle, Integer puissanceFiscale,
                              Integer puissanceRetenue, Double tauxKm) {
}
