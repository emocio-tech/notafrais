package fr.alderanconseil.notafrais.dto;

/**
 * Identifiants de connexion (formulaire ou {@code POST /api/auth/token}).
 */
public record LoginRequestDto(String email, String motDePasse) {
}
