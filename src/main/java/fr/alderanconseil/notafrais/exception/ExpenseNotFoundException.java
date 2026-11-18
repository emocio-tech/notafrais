package fr.alderanconseil.notafrais.exception;

/**
 * Signale qu'aucune note ou aucun employé ne correspond à l'identifiant demandé.
 */
public class ExpenseNotFoundException extends BusinessException {

    public ExpenseNotFoundException(String message) {
        super(message);
    }
}
