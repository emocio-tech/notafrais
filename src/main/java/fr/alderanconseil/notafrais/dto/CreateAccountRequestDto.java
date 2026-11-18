package fr.alderanconseil.notafrais.dto;

/**
 * Création d'un compte par l'administrateur.
 *
 * @param role      code du rôle ({@code ROLE_EMPLOYEE}...)
 * @param employeId fiche employé à lier, ou {@code null}
 * @param rhId      RH de cette fiche, ou {@code null}
 */
public record CreateAccountRequestDto(String email, String motDePasse, String role, Long employeId, Long rhId) {
}
