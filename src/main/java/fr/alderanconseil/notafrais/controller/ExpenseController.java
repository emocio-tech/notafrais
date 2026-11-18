package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.SavedExpense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.service.ExpenseService;
import fr.alderanconseil.notafrais.service.VatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
        List<Map<String, Object>> lignes = serviceNotes.listerNotes(employe, mois, statut)
                .stream().map(this::enJson).toList();
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("notes", lignes);
            model.addAttribute("employes", serviceNotes.listerEmployes());
            model.addAttribute("statuts", STATUTS);
            return "liste";
        }
        return ResponseEntity.ok(lignes);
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
        Map<String, Object> corps = enJson(serviceNotes.recupererNote(id));
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("note", corps);
            model.addAttribute("statuts", STATUTS);
            return "detail";
        }
        return ResponseEntity.ok(corps);
    }

    /**
     * Création depuis le formulaire HTML.
     */
    @PostMapping(value = "/notes", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String creerDepuisFormulaire(@RequestParam long employeId, @RequestParam String date,
                                        @RequestParam String categorie, @RequestParam String libelle,
                                        @RequestParam(required = false) Double montantHt,
                                        @RequestParam(required = false) Double distanceKm,
                                        Model model, RedirectAttributes redirection) {
        SavedExpense note;
        try {
            note = serviceNotes.enregistrerNote(employeId, date, categorie, libelle, montantHt, distanceKm);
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
    public ResponseEntity<Map<String, Object>> creerDepuisApi(@RequestBody Map<String, Object> corps) {
        SavedExpense note = serviceNotes.enregistrerNote(
                Long.parseLong(corps.get("employeId").toString()),
                corps.get("date").toString(),
                corps.get("categorie").toString(),
                corps.get("libelle").toString(),
                nombreOptionnel(corps, "montantHt"),
                nombreOptionnel(corps, "distanceKm"));
        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", note.id());
        if (note.indemniteKm() != null) {
            reponse.put("indemniteKm", note.indemniteKm());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(reponse);
    }

    private static Double nombreOptionnel(Map<String, Object> corps, String champ) {
        Object valeur = corps.get(champ);
        return valeur == null ? null : Double.parseDouble(valeur.toString());
    }

    @PostMapping("/notes/{id}/statut")
    public String changerStatut(@PathVariable long id, @RequestParam String statut) {
        serviceNotes.changerStatutNote(id, ExpenseStatus.valueOf(statut).name());
        return "redirect:/notes/" + id;
    }

    private Map<String, Object> enJson(Expense n) {
        double ttc = VatService.calculerTtc(n);
        double tva = Math.round((ttc - n.montantHt()) * 100) / 100.0;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.id());
        m.put("employeId", n.employeId());
        m.put("employe", n.employe());
        m.put("date", n.date());
        m.put("categorie", n.categorie());
        m.put("libelle", n.libelle());
        m.put("montantHt", n.montantHt());
        m.put("tva", tva);
        m.put("montantTtc", ttc);
        m.put("distanceKm", n.distanceKm());
        m.put("statut", n.statut());
        return m;
    }
}
