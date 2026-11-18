package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.CurrentUserDto;
import fr.alderanconseil.notafrais.security.CurrentUser;
import fr.alderanconseil.notafrais.service.AccountService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Met l'utilisateur connecté ({@code moi}) à disposition des pages : barre du haut,
 * navigation et actions selon le rôle. Absent pour un visiteur non connecté.
 */
@ControllerAdvice(assignableTypes = {ExpenseController.class, ReportController.class, AuthController.class,
        AccountController.class, AdminController.class})
public class CurrentUserAdvice {

    private final AccountService serviceComptes;

    public CurrentUserAdvice(AccountService serviceComptes) {
        this.serviceComptes = serviceComptes;
    }

    @ModelAttribute("moi")
    public CurrentUserDto moi(@AuthenticationPrincipal CurrentUser utilisateur) {
        return utilisateur == null ? null : serviceComptes.profil(utilisateur);
    }
}
