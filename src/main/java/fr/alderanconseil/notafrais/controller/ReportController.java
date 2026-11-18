package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.service.ExportService;
import fr.alderanconseil.notafrais.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.nio.charset.StandardCharsets;
import fr.alderanconseil.notafrais.dto.ReportLineDto;
import fr.alderanconseil.notafrais.security.CurrentUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;

/**
 * Export CSV et rapport mensuel des notes de frais validées : l'équipe d'un RH,
 * ou toute l'entreprise pour l'administrateur (rôle RH au minimum).
 */
@Controller
public class ReportController {

    private final ExportService serviceExport;
    private final ReportService serviceRapports;

    public ReportController(ExportService serviceExport, ReportService serviceRapports) {
        this.serviceExport = serviceExport;
        this.serviceRapports = serviceRapports;
    }

    /**
     * Télécharge le CSV des notes validées d'un mois donné.
     */
    @GetMapping("/export/{annee}/{mois}")
    public ResponseEntity<String> exportCsv(@AuthenticationPrincipal CurrentUser moi,
                                            @PathVariable int annee, @PathVariable int mois) {
        String csv = serviceExport.genererExportMensuel(moi, annee, mois);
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
    public Object rapport(@AuthenticationPrincipal CurrentUser moi, @PathVariable int annee, @PathVariable int mois,
                          @RequestHeader(value = "Accept", required = false) String accept,
                          Model model) {
        List<ReportLineDto> lignes = serviceRapports.calculerRapportMensuel(moi, annee, mois);
        if (accept != null && accept.contains("text/html")) {
            model.addAttribute("annee", annee);
            model.addAttribute("mois", mois);
            model.addAttribute("lignes", lignes);
            return "rapport";
        }
        return ResponseEntity.ok(lignes);
    }
}
