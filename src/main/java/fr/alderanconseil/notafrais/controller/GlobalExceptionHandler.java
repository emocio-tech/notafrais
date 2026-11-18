package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.exception.UnknownMileageRateException;
import fr.alderanconseil.notafrais.exception.InvalidCategoryException;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.exception.MealCeilingExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Traduit les erreurs métier en réponses HTTP, de façon centralisée.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExpenseNotFoundException.class)
    public ResponseEntity<Map<String, Object>> noteIntrouvable(ExpenseNotFoundException erreur) {
        return reponse(HttpStatus.NOT_FOUND, erreur);
    }

    @ExceptionHandler(InvalidCategoryException.class)
    public ResponseEntity<Map<String, Object>> categorieInvalide(InvalidCategoryException erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(MealCeilingExceededException.class)
    public ResponseEntity<Map<String, Object>> plafondDepasse(MealCeilingExceededException erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(UnknownMileageRateException.class)
    public ResponseEntity<Map<String, Object>> baremeInconnu(UnknownMileageRateException erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> erreurMetier(BusinessException erreur) {
        return reponse(HttpStatus.BAD_REQUEST, erreur);
    }

    private ResponseEntity<Map<String, Object>> reponse(HttpStatus statut, BusinessException erreur) {
        return ResponseEntity.status(statut).body(Map.of("erreur", erreur.getMessage()));
    }
}
