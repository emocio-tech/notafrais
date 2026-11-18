package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.modeles.Note;
import fr.alderanconseil.notafrais.modeles.Statut;
import fr.alderanconseil.notafrais.services.ServiceNotes;
import fr.alderanconseil.notafrais.services.ServiceTva;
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

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pages HTML et API JSON des notes de frais.
 */
@Controller
public class ControleurNotes {

    private static final List<String> STATUTS = Arrays.stream(Statut.values()).map(Statut::name).toList();

    private final ServiceNotes serviceNotes;

    public ControleurNotes(ServiceNotes serviceNotes) {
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
        model.addAttribute("employes", serviceNotes.listerEmployes());
        model.addAttribute("plafondRepas", serviceNotes.recupererPlafondRepas());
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
                                        @RequestParam double montantHt, Model model) {
        if (serviceNotes.depassePlafondRepas(categorie, montantHt)) {
            model.addAttribute("erreur",
                    String.format(java.util.Locale.FRENCH,
                            "Le montant dépasse le plafond repas (%.2f €).",
                            serviceNotes.recupererPlafondRepas()));
            model.addAttribute("employes", serviceNotes.listerEmployes());
            model.addAttribute("plafondRepas", serviceNotes.recupererPlafondRepas());
            return "nouvelle";
        }
        long id = serviceNotes.enregistrerNote(employeId, date, categorie, libelle, montantHt);
        return "redirect:/notes/" + id;
    }

    /**
     * Création depuis l'API JSON.
     */
    @PostMapping(value = "/notes", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> creerDepuisApi(@RequestBody Map<String, Object> corps) {
        long id = serviceNotes.enregistrerNote(
                Long.parseLong(corps.get("employeId").toString()),
                corps.get("date").toString(),
                corps.get("categorie").toString(),
                corps.get("libelle").toString(),
                Double.parseDouble(corps.get("montantHt").toString()));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @PostMapping("/notes/{id}/statut")
    public String changerStatut(@PathVariable long id, @RequestParam String statut) {
        serviceNotes.changerStatutNote(id, Statut.valueOf(statut).name());
        return "redirect:/notes/" + id;
    }

    private Map<String, Object> enJson(Note n) {
        double ttc = ServiceTva.calculerTtc(n.montantHt(), n.categorie());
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
        m.put("statut", n.statut());
        return m;
    }
}
