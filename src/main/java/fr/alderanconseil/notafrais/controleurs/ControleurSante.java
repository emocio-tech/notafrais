package fr.alderanconseil.notafrais.controleurs;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Point de contrôle de disponibilité de l'application.
 */
@RestController
public class ControleurSante {

    /**
     * GET /sante : renvoie {"statut": "ok"} tant que l'application répond.
     */
    @GetMapping("/sante")
    public Map<String, String> verifier() {
        return Map.of("statut", "ok");
    }
}
