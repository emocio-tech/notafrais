package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.erreurs.BaremeInconnu;
import fr.alderanconseil.notafrais.erreurs.CategorieInvalide;
import fr.alderanconseil.notafrais.erreurs.ErreurMetier;
import fr.alderanconseil.notafrais.erreurs.NoteIntrouvable;
import fr.alderanconseil.notafrais.erreurs.PlafondDepasse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Traduit les erreurs métier en réponses HTTP, de façon centralisée.
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(NoteIntrouvable.class)
    public ResponseEntity<Map<String, Object>> noteIntrouvable(NoteIntrouvable erreur) {
        return reponse(HttpStatus.NOT_FOUND, erreur);
    }

    @ExceptionHandler(CategorieInvalide.class)
    public ResponseEntity<Map<String, Object>> categorieInvalide(CategorieInvalide erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(PlafondDepasse.class)
    public ResponseEntity<Map<String, Object>> plafondDepasse(PlafondDepasse erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(BaremeInconnu.class)
    public ResponseEntity<Map<String, Object>> baremeInconnu(BaremeInconnu erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(ErreurMetier.class)
    public ResponseEntity<Map<String, Object>> erreurMetier(ErreurMetier erreur) {
        return reponse(HttpStatus.BAD_REQUEST, erreur);
    }

    private ResponseEntity<Map<String, Object>> reponse(HttpStatus statut, ErreurMetier erreur) {
        return ResponseEntity.status(statut).body(Map.of("erreur", erreur.getMessage()));
    }
}
