package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.services.ServiceIndemnitesKm;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API JSON de calcul des indemnités kilométriques.
 */
@RestController
public class ControleurIndemnites {

    private final ServiceIndemnitesKm serviceIndemnitesKm;

    public ControleurIndemnites(ServiceIndemnitesKm serviceIndemnitesKm) {
        this.serviceIndemnitesKm = serviceIndemnitesKm;
    }

    /**
     * Indemnité d'un déplacement, ex. GET /indemnites-km?puissance=5&distance=120.
     */
    @GetMapping("/indemnites-km")
    public Map<String, Object> calculer(@RequestParam int puissance, @RequestParam double distance) {
        double indemnite = serviceIndemnitesKm.calculerIndemnite(puissance, distance);
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("puissanceFiscale", puissance);
        corps.put("distanceKm", distance);
        corps.put("tauxParKm", serviceIndemnitesKm.recupererTauxParKm(puissance));
        corps.put("indemnite", indemnite);
        return corps;
    }
}
