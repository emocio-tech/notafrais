package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.services.ServiceExport;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.charset.StandardCharsets;

/**
 * Export CSV mensuel des notes de frais.
 */
@Controller
public class ControleurReports {

    private final ServiceExport export;

    public ControleurReports(ServiceExport export) {
        this.export = export;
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
}
