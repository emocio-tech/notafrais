package fr.alderanconseil.notafrais.exception;

/**
 * Signale qu'aucun barème kilométrique n'existe pour la puissance fiscale demandée.
 */
public class UnknownMileageRateException extends BusinessException {

    public UnknownMileageRateException(String message) {
        super(message);
    }
}
