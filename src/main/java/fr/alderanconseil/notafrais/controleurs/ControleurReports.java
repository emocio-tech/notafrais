package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.modeles.Notes;
import fr.alderanconseil.notafrais.modeles.Statut;
import fr.alderanconseil.notafrais.services.ServiceExport;
import fr.alderanconseil.notafrais.services.ServiceTva;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Export CSV et rapport mensuel des notes de frais.
 */
@Controller
public class ControleurReports {

    private final ServiceExport export;
    private final Notes notes;

    public ControleurReports(ServiceExport export, Notes notes) {
        this.export = export;
        this.notes = notes;
    }

    /**
     * Télécharge le CSV des notes validées d'un mois donné.
     */
    @GetMapping("/export/{annee}/{mois}")
    public ResponseEntity<String> exportCsv(@PathVariable int annee, @PathVariable int mois) {
        String csv = export.exportMensuel(annee, mois);
        String nom = String.format("notes-%04d-%02d.csv", annee, mois);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nom + "\"")
                .body(csv);
    }

    /**
     * Rapport mensuel : total TTC des notes validées par employé.
     * Page HTML ou JSON selon l'en-tête Accept.
     */
    @GetMapping("/rapports/{annee}/{mois}")
    public Object rapport(@PathVariable int annee, @PathVariable int mois,
                          @RequestHeader(value = "Accept", required = false) String accept,
                          Model model) {
        Map<String, Double> totaux = new TreeMap<>();
        for (Notes.Note note : notes.notesDuMois(annee, mois)) {
            if (!Statut.VALIDEE.name().equals(note.statut())) {
                continue;
            }
            double ttc = ServiceTva.calculeTtc(note.montantHt(), note.categorie());
            totaux.merge(note.employe(), ttc, Double::sum);
        }
        List<Map<String, Object>> lignes = new ArrayList<>();
        totaux.forEach((employe, total) -> {
            Map<String, Object> ligne = new LinkedHashMap<>();
            ligne.put("employe", employe);
            ligne.put("totalTtc", Math.round(total * 100) / 100.0);
            lignes.add(ligne);
        });
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("annee", annee);
            model.addAttribute("mois", mois);
            model.addAttribute("lignes", lignes);
            return "rapport";
        }
        return ResponseEntity.ok(lignes);
    }
}
