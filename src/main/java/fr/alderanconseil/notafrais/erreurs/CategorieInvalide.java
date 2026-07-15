package fr.alderanconseil.notafrais.erreurs;

/**
 * Signale une catégorie de note de frais inconnue.
 */
public class CategorieInvalide extends ErreurMetier {

    public CategorieInvalide(String message) {
        super(message);
    }
}
