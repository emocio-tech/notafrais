package fr.alderanconseil.notafrais.dto;

/**
 * Employé proposé dans les listes de choix (filtre de la liste des notes).
 *
 * @param libelle nom complet de l'employé
 */
public record EmployeeDto(Long id, String libelle) {
}
