package fr.alderanconseil.notafrais.erreurs;

/**
 * Signale qu'une note de repas dépasse le plafond de remboursement autorisé.
 */
public class PlafondDepasse extends ErreurMetier {

    public PlafondDepasse(String message) {
        super(message);
    }
}
