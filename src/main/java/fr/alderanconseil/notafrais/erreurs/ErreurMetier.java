package fr.alderanconseil.notafrais.erreurs;

/**
 * Signale une règle métier non respectée. Classe de base des erreurs du domaine.
 */
public class ErreurMetier extends RuntimeException {

    public ErreurMetier(String message) {
        super(message);
    }
}
