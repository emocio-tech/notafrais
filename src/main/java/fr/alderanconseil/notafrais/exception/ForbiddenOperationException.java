package fr.alderanconseil.notafrais.exception;

/**
 * L'utilisateur connecté n'a pas le droit d'effectuer cette opération (traduite en 403).
 * Le message explique la règle en cause.
 */
public class ForbiddenOperationException extends BusinessException {

    public ForbiddenOperationException(String message) {
        super(message);
    }
}
