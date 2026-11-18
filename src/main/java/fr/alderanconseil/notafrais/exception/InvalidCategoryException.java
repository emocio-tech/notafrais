package fr.alderanconseil.notafrais.exception;

/**
 * Signale une catégorie de note de frais inconnue.
 */
public class InvalidCategoryException extends BusinessException {

    public InvalidCategoryException(String message) {
        super(message);
    }
}
