package fr.alderanconseil.notafrais.dto;

/**
 * Compte de connexion, pour la page d'administration.
 *
 * @param employeNom nom de l'employé lié, ou {@code null}
 * @param rhNom      nom du RH de l'employé lié, ou {@code null}
 */
public record AccountDto(Long id, String email, String role, String roleLibelle, Long employeId,
                         String employeNom, Long rhId, String rhNom) {
}
