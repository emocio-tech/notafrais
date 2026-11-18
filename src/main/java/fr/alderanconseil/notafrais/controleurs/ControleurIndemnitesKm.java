package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.modeles.IndemniteKm;
import fr.alderanconseil.notafrais.services.ServiceIndemnitesKm;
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

    public ControleurIndemnitesKm(ServiceIndemnitesKm serviceIndemnitesKm) {
        this.serviceIndemnitesKm = serviceIndemnitesKm;
    }

    /**
     * Indemnité d'un déplacement pour une puissance fiscale et une distance données.
     * Le champ {@code ajustement} explique si la puissance a été ramenée dans le barème.
     */
    @GetMapping("/indemnites-km")
    public ResponseEntity<IndemniteKm> calculer(@RequestParam int puissanceFiscale,
                                                @RequestParam double distanceKm) {
        return ResponseEntity.ok(serviceIndemnitesKm.calculerIndemnite(puissanceFiscale, distanceKm));
    }
}
