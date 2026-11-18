package fr.alderanconseil.notafrais.erreurs;

/**
 * Signale qu'aucun barème kilométrique n'existe pour la puissance fiscale demandée.
 */
public class BaremeInconnu extends ErreurMetier {

    public BaremeInconnu(String message) {
        super(message);
    }
}
