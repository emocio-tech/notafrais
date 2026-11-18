package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.ErrorDto;
import fr.alderanconseil.notafrais.exception.UnknownMileageRateException;
import fr.alderanconseil.notafrais.exception.InvalidCategoryException;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.exception.MealCeilingExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les erreurs métier en réponses HTTP, de façon centralisée.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExpenseNotFoundException.class)
    public ResponseEntity<ErrorDto> noteIntrouvable(ExpenseNotFoundException erreur) {
        return reponse(HttpStatus.NOT_FOUND, erreur);
    }

    @ExceptionHandler(InvalidCategoryException.class)
    public ResponseEntity<ErrorDto> categorieInvalide(InvalidCategoryException erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(MealCeilingExceededException.class)
    public ResponseEntity<ErrorDto> plafondDepasse(MealCeilingExceededException erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(UnknownMileageRateException.class)
    public ResponseEntity<ErrorDto> baremeInconnu(UnknownMileageRateException erreur) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, erreur);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorDto> erreurMetier(BusinessException erreur) {
        return reponse(HttpStatus.BAD_REQUEST, erreur);
    }

    private ResponseEntity<ErrorDto> reponse(HttpStatus statut, BusinessException erreur) {
        return ResponseEntity.status(statut).body(new ErrorDto(erreur.getMessage()));
    }
}
