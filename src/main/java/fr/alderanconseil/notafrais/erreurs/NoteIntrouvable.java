package fr.alderanconseil.notafrais.erreurs;

/**
 * Signale qu'aucune note ou aucun employé ne correspond à l'identifiant demandé.
 */
public class NoteIntrouvable extends ErreurMetier {

    public NoteIntrouvable(String message) {
        super(message);
    }
}
