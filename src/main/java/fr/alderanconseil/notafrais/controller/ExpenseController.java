package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.ExpenseDto;
import fr.alderanconseil.notafrais.dto.ExpenseRequestDto;
import fr.alderanconseil.notafrais.dto.SavedExpenseDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.service.ExpenseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

/**
 * Pages HTML et API JSON des notes de frais.
 */
@Controller
public class ExpenseController {

    private static final List<String> STATUTS = Arrays.stream(ExpenseStatus.values()).map(ExpenseStatus::name).toList();

    private final ExpenseService serviceNotes;

    public ExpenseController(ExpenseService serviceNotes) {
        this.serviceNotes = serviceNotes;
    }

    /**
     * Liste des notes : page HTML ou JSON selon l'en-tête Accept.
     */
    @GetMapping({"/", "/notes"})
    public Object liste(@RequestParam(required = false) Long employe,
                        @RequestParam(required = false) String mois,
                        @RequestParam(name = "status", required = false) String statut,
                        @RequestHeader(value = "Accept", required = false) String accept,
                        Model model) {
        List<ExpenseDto> notes = serviceNotes.listerNotes(employe, mois, statut);
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("notes", notes);
            model.addAttribute("employes", serviceNotes.listerEmployes());
            model.addAttribute("statuts", STATUTS);
            return "liste";
        }
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/notes/nouvelle")
    public String nouvelle(Model model) {
        model.addAttribute("employes", serviceNotes.listerEmployesPourSaisie());
        return "nouvelle";
    }

    /**
     * Détail d'une note : page HTML ou JSON selon l'en-tête Accept.
     */
    @GetMapping("/notes/{id}")
    public Object detail(@PathVariable long id,
                         @RequestHeader(value = "Accept", required = false) String accept,
                         Model model) {
        ExpenseDto note = serviceNotes.recupererNote(id);
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("note", note);
            model.addAttribute("statuts", STATUTS);
            return "detail";
        }
        return ResponseEntity.ok(note);
    }

    /**
     * Création depuis le formulaire HTML (champs liés au {@link ExpenseRequestDto}).
     */
    @PostMapping(value = "/notes", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String creerDepuisFormulaire(@ModelAttribute ExpenseRequestDto requete,
                                        Model model, RedirectAttributes redirection) {
        SavedExpenseDto note;
        try {
            note = serviceNotes.enregistrerNote(requete);
        } catch (BusinessException erreur) {
            model.addAttribute("erreur", erreur.getMessage());
            model.addAttribute("employes", serviceNotes.listerEmployesPourSaisie());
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
    public ResponseEntity<SavedExpenseDto> creerDepuisApi(@RequestBody ExpenseRequestDto requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceNotes.enregistrerNote(requete));
    }

    @PostMapping("/notes/{id}/statut")
    public String changerStatut(@PathVariable long id, @RequestParam String statut) {
        serviceNotes.changerStatutNote(id, ExpenseStatus.valueOf(statut).name());
        return "redirect:/notes/" + id;
    }
}
