package fr.alderanconseil.notafrais.dto;

/**
 * Modification d'un compte par l'administrateur : rôle, fiche employé liée et RH de cette fiche.
 */
public record UpdateAccountRequestDto(String role, Long employeId, Long rhId) {
}
