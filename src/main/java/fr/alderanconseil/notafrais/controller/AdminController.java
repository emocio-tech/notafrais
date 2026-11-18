package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.CreateAccountRequestDto;
import fr.alderanconseil.notafrais.dto.UpdateAccountRequestDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.security.CurrentUser;
import fr.alderanconseil.notafrais.service.AccountService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Administration des comptes (rôle {@code ROLE_ADMIN}) : création, rôle, fiche employé liée
 * et RH de cette fiche.
 */
@Controller
public class AdminController {

    private final AccountService serviceComptes;

    public AdminController(AccountService serviceComptes) {
        this.serviceComptes = serviceComptes;
    }

    @GetMapping("/admin/comptes")
    public String comptes(Model model) {
        remplir(model);
        return "admin/comptes";
    }

    @PostMapping("/admin/comptes")
    public String creer(@ModelAttribute CreateAccountRequestDto requete, Model model, RedirectAttributes redirection) {
        try {
            serviceComptes.creer(requete);
        } catch (BusinessException erreur) {
            model.addAttribute("erreur", erreur.getMessage());
            model.addAttribute("saisie", requete);
            remplir(model);
            return "admin/comptes";
        }
        redirection.addFlashAttribute("information", "Compte " + requete.email().trim() + " créé.");
        return "redirect:/admin/comptes";
    }

    @PostMapping("/admin/comptes/{id}")
    public String modifier(@AuthenticationPrincipal CurrentUser administrateur, @PathVariable long id,
                           @ModelAttribute UpdateAccountRequestDto requete, Model model,
                           RedirectAttributes redirection) {
        try {
            serviceComptes.modifier(administrateur, id, requete);
        } catch (BusinessException erreur) {
            model.addAttribute("erreur", erreur.getMessage());
            remplir(model);
            return "admin/comptes";
        }
        redirection.addFlashAttribute("information", "Compte mis à jour.");
        return "redirect:/admin/comptes";
    }

    private void remplir(Model model) {
        model.addAttribute("comptes", serviceComptes.listerComptes());
        model.addAttribute("roles", serviceComptes.listerRoles());
        model.addAttribute("employes", serviceComptes.listerEmployes());
        model.addAttribute("rhs", serviceComptes.listerRh());
    }
}
