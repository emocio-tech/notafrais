package fr.alderanconseil.notafrais.controleurs;

import fr.alderanconseil.notafrais.services.ServiceNotes;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * API JSON des employés, utilisée par le front pour les filtres et le formulaire de note.
 */
@RestController
public class ControleurEmployes {

    private final ServiceNotes serviceNotes;

    public ControleurEmployes(ServiceNotes serviceNotes) {
        this.serviceNotes = serviceNotes;
    }

    /**
     * GET /employes : identifiant et nom complet de chaque employé, triés par nom complet.
     */
    @GetMapping("/employes")
    public List<Map<String, Object>> lister() {
        return serviceNotes.listerEmployes();
    }
}
