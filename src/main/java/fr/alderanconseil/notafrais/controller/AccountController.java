package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.PasswordChangeRequestDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.security.CurrentUser;
import fr.alderanconseil.notafrais.security.SecurityErrorHandlers;
import jakarta.servlet.http.HttpServletRequest;
import fr.alderanconseil.notafrais.service.AccountService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pages liées au compte de l'utilisateur connecté : compte sans accès, mot de passe,
 * et page d'accès refusé.
 */
@Controller
public class AccountController {

    private final AccountService serviceComptes;

    public AccountController(AccountService serviceComptes) {
        this.serviceComptes = serviceComptes;
    }

    /**
     * Compte {@code ROLE_USER} : connecté, mais sans accès aux notes de frais.
     */
    @GetMapping("/compte-en-attente")
    public String compteEnAttente(@AuthenticationPrincipal CurrentUser utilisateur) {
        if (utilisateur.aAuMoins(Role.ROLE_EMPLOYEE)) {
            return "redirect:/notes";
        }
        return "compte-en-attente";
    }

    @GetMapping("/mon-compte")
    public String monCompte() {
        return "mon-compte";
    }

    @PostMapping("/mon-compte")
    public String changerMotDePasse(@AuthenticationPrincipal CurrentUser utilisateur,
                                    @ModelAttribute PasswordChangeRequestDto requete,
                                    Model model, RedirectAttributes redirection) {
        try {
            serviceComptes.changerMotDePasse(utilisateur, requete);
        } catch (BusinessException erreur) {
            model.addAttribute("erreur", erreur.getMessage());
            return "mon-compte";
        }
        redirection.addFlashAttribute("information", "Votre mot de passe a été changé.");
        return "redirect:/mon-compte";
    }

    /**
     * Page d'accès refusé, affichée par la sécurité quand le rôle ne permet pas la page demandée.
     */
    @RequestMapping("/acces-refuse")
    public String accesRefuse(HttpServletRequest requete, Model model) {
        Object message = requete.getAttribute(SecurityErrorHandlers.ATTRIBUT_MESSAGE);
        model.addAttribute("titre", "Accès refusé");
        model.addAttribute("message", message != null ? message
                : "Votre rôle ne vous permet pas d'accéder à cette page.");
        return "erreur";
    }
}
