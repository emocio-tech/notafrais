package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.ErrorDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.exception.ForbiddenOperationException;
import fr.alderanconseil.notafrais.exception.InvalidCategoryException;
import fr.alderanconseil.notafrais.exception.InvalidCredentialsException;
import fr.alderanconseil.notafrais.exception.MealCeilingExceededException;
import fr.alderanconseil.notafrais.exception.UnknownMileageRateException;
import fr.alderanconseil.notafrais.security.CurrentUser;
import fr.alderanconseil.notafrais.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Traduit les erreurs métier en réponses HTTP, de façon centralisée : corps JSON
 * {@code {"erreur": "..."}} pour l'API, page {@code erreur.html} pour un navigateur.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private final AccountService serviceComptes;

    public GlobalExceptionHandler(AccountService serviceComptes) {
        this.serviceComptes = serviceComptes;
    }

    @ExceptionHandler(ExpenseNotFoundException.class)
    public Object noteIntrouvable(ExpenseNotFoundException erreur, HttpServletRequest requete) {
        return reponse(HttpStatus.NOT_FOUND, "Page introuvable", erreur, requete);
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public Object operationInterdite(ForbiddenOperationException erreur, HttpServletRequest requete) {
        return reponse(HttpStatus.FORBIDDEN, "Accès refusé", erreur, requete);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public Object identifiantsIncorrects(InvalidCredentialsException erreur, HttpServletRequest requete) {
        return reponse(HttpStatus.UNAUTHORIZED, "Connexion refusée", erreur, requete);
    }

    @ExceptionHandler(InvalidCategoryException.class)
    public Object categorieInvalide(InvalidCategoryException erreur, HttpServletRequest requete) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, "Saisie refusée", erreur, requete);
    }

    @ExceptionHandler(MealCeilingExceededException.class)
    public Object plafondDepasse(MealCeilingExceededException erreur, HttpServletRequest requete) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, "Saisie refusée", erreur, requete);
    }

    @ExceptionHandler(UnknownMileageRateException.class)
    public Object baremeInconnu(UnknownMileageRateException erreur, HttpServletRequest requete) {
        return reponse(HttpStatus.UNPROCESSABLE_CONTENT, "Calcul impossible", erreur, requete);
    }

    @ExceptionHandler(BusinessException.class)
    public Object erreurMetier(BusinessException erreur, HttpServletRequest requete) {
        return reponse(HttpStatus.BAD_REQUEST, "Opération impossible", erreur, requete);
    }

    private Object reponse(HttpStatus statut, String titre, BusinessException erreur, HttpServletRequest requete) {
        String accept = requete.getHeader(HttpHeaders.ACCEPT);
        if (accept == null || !accept.contains(MediaType.TEXT_HTML_VALUE)) {
            return ResponseEntity.status(statut).body(new ErrorDto(erreur.getMessage()));
        }
        ModelAndView page = new ModelAndView("erreur", statut);
        page.addObject("titre", titre);
        page.addObject("message", erreur.getMessage());
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification != null && authentification.getPrincipal() instanceof CurrentUser utilisateur) {
            page.addObject("moi", serviceComptes.profil(utilisateur));
        }
        return page;
    }
}
