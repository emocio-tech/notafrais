package fr.alderanconseil.notafrais.exception;

/**
 * Signale une règle métier non respectée. Classe de base des erreurs du domaine.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
