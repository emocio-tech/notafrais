package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.modeles.Notes;
import fr.alderanconseil.notafrais.modeles.Statut;
import fr.alderanconseil.notafrais.services.ServiceTva;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.Optional;

/**
 * Pages HTML et API JSON des notes de frais.
 */
@Controller
public class ControleurNotes {

    private static final List<String> STATUTS = Arrays.stream(Statut.values()).map(Statut::name).toList();

    private final Notes notes;

    @Value("${notafrais.plafond-repas-eur}")
    private double plafondRepas;

    public ControleurNotes(Notes notes) {
        this.notes = notes;
    }

    /**
     * Liste des notes : page HTML ou JSON selon l'en-tête Accept.
     */
    @GetMapping({"/", "/notes"})
    public Object liste(@RequestParam(required = false) Long employe,
                        @RequestParam(required = false) String mois,
                        @RequestParam(required = false) String statut,
                        @RequestHeader(value = "Accept", required = false) String accept,
                        Model model) {
        List<Map<String, Object>> lignes = notes.lister(employe, mois, statut)
                .stream().map(this::enJson).toList();
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("notes", lignes);
            model.addAttribute("employes", notes.employes());
            model.addAttribute("statuts", STATUTS);
            return "liste";
        }
        return ResponseEntity.ok(lignes);
    }

    @GetMapping("/notes/nouvelle")
    public String nouvelle(Model model) {
        model.addAttribute("employes", notes.employes());
        return "nouvelle";
    }

    /**
     * Détail d'une note : page HTML ou JSON selon l'en-tête Accept.
     */
    @GetMapping("/notes/{id}")
    public Object detail(@PathVariable long id,
                         @RequestHeader(value = "Accept", required = false) String accept,
                         Model model) {
        Optional<Notes.Note> note = notes.parId(id);
        if (note.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Map<String, Object> corps = enJson(note.get());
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
        if ("Restaurant".equals(categorie) && ServiceTva.calculeTtc(montantHt, categorie) > plafondRepas) {
            model.addAttribute("erreur",
                    String.format(java.util.Locale.FRENCH,
                            "Le montant dépasse le plafond repas (%.2f €).", plafondRepas));
            model.addAttribute("employes", notes.employes());
            return "nouvelle";
        }
        long id = notes.creer(employeId, date, categorie, libelle, montantHt);
        return "redirect:/notes/" + id;
    }

    /**
     * Création depuis l'API JSON.
     */
    @PostMapping(value = "/notes", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> creerDepuisApi(@RequestBody Map<String, Object> corps) {
        long id = notes.creer(
                Long.parseLong(corps.get("employeId").toString()),
                corps.get("date").toString(),
                corps.get("categorie").toString(),
                corps.get("libelle").toString(),
                Double.parseDouble(corps.get("montantHt").toString()));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @PostMapping("/notes/{id}/statut")
    public String changerStatut(@PathVariable long id, @RequestParam String statut) {
        notes.changerStatut(id, Statut.valueOf(statut).name());
        return "redirect:/notes/" + id;
    }

    private Map<String, Object> enJson(Notes.Note n) {
        double ttc = ServiceTva.calculeTtc(n.montantHt(), n.categorie());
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
