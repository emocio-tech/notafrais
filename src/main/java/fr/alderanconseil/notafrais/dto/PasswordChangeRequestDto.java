package fr.alderanconseil.notafrais.dto;

/**
 * Changement de son propre mot de passe.
 */
public record PasswordChangeRequestDto(String ancienMotDePasse, String nouveauMotDePasse, String confirmation) {
}
