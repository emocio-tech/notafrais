package fr.alderanconseil.notafrais.dto;

/**
 * Jeton JWT délivré par {@code POST /api/auth/token}, à envoyer en {@code Authorization: Bearer}.
 *
 * @param expireDans durée de validité en secondes
 */
public record TokenDto(String token, String type, long expireDans) {
}
