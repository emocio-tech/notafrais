package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.modeles.IndemniteKm;
import fr.alderanconseil.notafrais.services.ServiceIndemnitesKm;
import fr.alderanconseil.notafrais.services.ServiceNotes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API JSON de calcul des indemnités kilométriques.
 */
@RestController
public class ControleurIndemnitesKm {

    private final ServiceIndemnitesKm serviceIndemnitesKm;
    private final ServiceNotes serviceNotes;

    public ControleurIndemnitesKm(ServiceIndemnitesKm serviceIndemnitesKm, ServiceNotes serviceNotes) {
        this.serviceIndemnitesKm = serviceIndemnitesKm;
        this.serviceNotes = serviceNotes;
    }

    /**
     * Indemnité d'un déplacement pour une puissance fiscale et une distance données.
     * Le champ {@code ajustement} explique si la puissance a été ramenée dans le barème.
     */
    @GetMapping(value = "/indemnites-km", params = "puissanceFiscale")
    public ResponseEntity<IndemniteKm> calculer(@RequestParam int puissanceFiscale,
                                                @RequestParam double distanceKm) {
        return ResponseEntity.ok(serviceIndemnitesKm.calculerIndemnite(puissanceFiscale, distanceKm));
    }

    /**
     * Indemnité d'un déplacement d'un employé, selon la puissance fiscale de son véhicule.
     * Utilisé par le formulaire de saisie pour afficher le montant HT à la volée.
     */
    @GetMapping(value = "/indemnites-km", params = "employeId")
    public ResponseEntity<IndemniteKm> calculerPourEmploye(@RequestParam long employeId,
                                                           @RequestParam double distanceKm) {
        return ResponseEntity.ok(serviceNotes.calculerIndemniteEmploye(employeId, distanceKm));
    }
}
