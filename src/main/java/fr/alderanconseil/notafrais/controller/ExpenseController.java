package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.ExpenseDto;
import fr.alderanconseil.notafrais.dto.ExpenseRequestDto;
import fr.alderanconseil.notafrais.dto.SavedExpenseDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.model.ExpenseView;
import fr.alderanconseil.notafrais.security.CurrentUser;
import fr.alderanconseil.notafrais.service.ExpenseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Pages HTML et API JSON des notes de frais. Chaque action s'exécute au nom de l'utilisateur
 * connecté : les services n'exposent que les notes qu'il a le droit de voir ou de traiter.
 */
@Controller
public class ExpenseController {

    private static final List<String> STATUTS = Arrays.stream(ExpenseStatus.values()).map(ExpenseStatus::name).toList();

    /** Message affiché après chaque décision sur une note. */
    private static final Map<ExpenseStatus, String> DECISIONS = Map.of(
            ExpenseStatus.VALIDEE, "La note a été validée.",
            ExpenseStatus.REFUSEE, "La note a été refusée.",
            ExpenseStatus.SOUMISE, "La note a été remise en attente de validation.");

    private final ExpenseService serviceNotes;

    public ExpenseController(ExpenseService serviceNotes) {
        this.serviceNotes = serviceNotes;
    }

    /**
     * Liste des notes de la vue demandée ({@code vue} : mes-notes, equipe, toutes) :
     * page HTML ou JSON selon l'en-tête Accept.
     */
    @GetMapping({"/", "/notes"})
    public Object liste(@AuthenticationPrincipal CurrentUser moi,
                        @RequestParam(required = false) String vue,
                        @RequestParam(required = false) Long employe,
                        @RequestParam(required = false) String mois,
                        @RequestParam(name = "status", required = false) String statut,
                        @RequestHeader(value = "Accept", required = false) String accept,
                        Model model) {
        ExpenseView vueAffichee = serviceNotes.resoudreVue(moi, vue);
        List<ExpenseDto> notes = serviceNotes.listerNotes(moi, vueAffichee, employe, mois, statut);
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("vue", vueAffichee);
            model.addAttribute("notes", notes);
            model.addAttribute("employes", serviceNotes.listerEmployes(moi, vueAffichee));
            model.addAttribute("statuts", STATUTS);
            return "liste";
        }
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/notes/nouvelle")
    public String nouvelle(@AuthenticationPrincipal CurrentUser moi, Model model) {
        model.addAttribute("employes", serviceNotes.listerEmployesPourSaisie(moi));
        return "nouvelle";
    }

    /**
     * Détail d'une note : page HTML (avec les décisions possibles) ou JSON selon l'en-tête Accept.
     */
    @GetMapping("/notes/{id}")
    public Object detail(@AuthenticationPrincipal CurrentUser moi, @PathVariable long id,
                         @RequestHeader(value = "Accept", required = false) String accept,
                         Model model) {
        ExpenseDto note = serviceNotes.recupererNote(moi, id);
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("note", note);
            model.addAttribute("droits", serviceNotes.permissions(moi, id));
            return "detail";
        }
        return ResponseEntity.ok(note);
    }

    /**
     * Création depuis le formulaire HTML (champs liés au {@link ExpenseRequestDto}).
     */
    @PostMapping(value = "/notes", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String creerDepuisFormulaire(@AuthenticationPrincipal CurrentUser moi,
                                        @ModelAttribute ExpenseRequestDto requete,
                                        Model model, RedirectAttributes redirection) {
        SavedExpenseDto note;
        try {
            note = serviceNotes.enregistrerNote(moi, requete);
        } catch (BusinessException erreur) {
            model.addAttribute("erreur", erreur.getMessage());
            model.addAttribute("employes", serviceNotes.listerEmployesPourSaisie(moi));
            return "nouvelle";
        }
        if (note.indemniteKm() != null && note.indemniteKm().ajustement() != null) {
            redirection.addFlashAttribute("information", note.indemniteKm().ajustement());
        }
        return "redirect:/notes/" + note.id();
    }

    /**
     * Création depuis l'API JSON. Pour un déplacement en voiture personnelle (champ
     * {@code distanceKm}), la réponse détaille le calcul de l'indemnité kilométrique.
     */
    @PostMapping(value = "/notes", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<SavedExpenseDto> creerDepuisApi(@AuthenticationPrincipal CurrentUser moi,
                                                          @RequestBody ExpenseRequestDto requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceNotes.enregistrerNote(moi, requete));
    }

    /**
     * Décision sur une note (valider, refuser, remettre en attente) : réservée au RH de son
     * auteur et à l'administrateur.
     */
    @PostMapping("/notes/{id}/statut")
    public String changerStatut(@AuthenticationPrincipal CurrentUser moi, @PathVariable long id,
                                @RequestParam String statut, RedirectAttributes redirection) {
        ExpenseStatus nouveauStatut = ExpenseStatus.valueOf(statut);
        serviceNotes.changerStatutNote(moi, id, nouveauStatut);
        redirection.addFlashAttribute("information", DECISIONS.get(nouveauStatut));
        return "redirect:/notes/" + id;
    }
}
