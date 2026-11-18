package fr.alderanconseil.notafrais.controller;

import fr.alderanconseil.notafrais.dto.MileageAllowanceDto;
import fr.alderanconseil.notafrais.security.CurrentUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import fr.alderanconseil.notafrais.service.MileageAllowanceService;
import fr.alderanconseil.notafrais.service.ExpenseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API JSON de calcul des indemnités kilométriques.
 */
@RestController
public class MileageAllowanceController {

    private final MileageAllowanceService serviceIndemnitesKm;
    private final ExpenseService serviceNotes;

    public MileageAllowanceController(MileageAllowanceService serviceIndemnitesKm, ExpenseService serviceNotes) {
        this.serviceIndemnitesKm = serviceIndemnitesKm;
        this.serviceNotes = serviceNotes;
    }

    /**
     * Indemnité d'un déplacement pour une puissance fiscale et une distance données.
     * Le champ {@code ajustement} explique si la puissance a été ramenée dans le barème.
     */
    @GetMapping(value = "/indemnites-km", params = "puissanceFiscale")
    public ResponseEntity<MileageAllowanceDto> calculer(@RequestParam int puissanceFiscale,
                                                @RequestParam double distanceKm) {
        return ResponseEntity.ok(serviceIndemnitesKm.simulerIndemnite(puissanceFiscale, distanceKm));
    }

    /**
     * Indemnité d'un déplacement d'un employé, selon la puissance fiscale de son véhicule.
     * Utilisé par le formulaire de saisie pour afficher le montant HT à la volée.
     * Réservé à l'employé lui-même, à son RH et à l'administrateur.
     */
    @GetMapping(value = "/indemnites-km", params = "employeId")
    public ResponseEntity<MileageAllowanceDto> calculerPourEmploye(@AuthenticationPrincipal CurrentUser moi,
                                                                   @RequestParam long employeId,
                                                           @RequestParam double distanceKm) {
        return ResponseEntity.ok(serviceNotes.simulerIndemniteEmploye(moi, employeId, distanceKm));
    }
}
