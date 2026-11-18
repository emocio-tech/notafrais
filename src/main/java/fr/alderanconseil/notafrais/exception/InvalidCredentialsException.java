package fr.alderanconseil.notafrais.exception;

/**
 * Email ou mot de passe incorrect à la connexion (traduite en 401).
 */
public class InvalidCredentialsException extends BusinessException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
