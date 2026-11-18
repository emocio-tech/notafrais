package fr.alderanconseil.notafrais.exception;

/**
 * Signale qu'une note de repas dépasse le plafond de remboursement autorisé.
 */
public class MealCeilingExceededException extends BusinessException {

    public MealCeilingExceededException(String message) {
        super(message);
    }
}
