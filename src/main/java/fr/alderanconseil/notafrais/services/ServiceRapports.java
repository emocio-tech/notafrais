package fr.alderanconseil.notafrais.services;

import fr.alderanconseil.notafrais.bdd.BaseDonnees;
import fr.alderanconseil.notafrais.modeles.Note;
import fr.alderanconseil.notafrais.modeles.Statut;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Rapports mensuels de notes de frais : agrégats des montants validés.
 */
@Service
public class ServiceRapports {

    private final BaseDonnees bdd;

    public ServiceRapports(BaseDonnees bdd) {
        this.bdd = bdd;
    }

    /**
     * Calcule le total TTC des notes validées de chaque employé sur un mois,
     * trié par employé.
     */
    public List<Map<String, Object>> calculerRapportMensuel(int annee, int mois) {
        Map<String, Double> totaux = new TreeMap<>();
        for (Note note : bdd.listerNotesDuMois(annee, mois)) {
            if (!Statut.VALIDEE.name().equals(note.statut())) {
                continue;
            }
            double ttc = ServiceTva.calculerTtc(note.montantHt(), note.categorie());
            totaux.merge(note.employe(), ttc, Double::sum);
        }
        List<Map<String, Object>> lignes = new ArrayList<>();
        totaux.forEach((employe, total) -> {
            Map<String, Object> ligne = new LinkedHashMap<>();
            ligne.put("employe", employe);
            ligne.put("totalTtc", Math.round(total * 100) / 100.0);
            lignes.add(ligne);
        });
        return lignes;
    }
}
