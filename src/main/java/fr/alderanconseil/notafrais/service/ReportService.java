package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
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
public class ReportService {

    private final ExpenseRepository bdd;
    private final EmployeeRepository employeRepository;

    public ReportService(ExpenseRepository bdd, EmployeeRepository employeRepository) {
        this.bdd = bdd;
        this.employeRepository = employeRepository;
    }

    /**
     * Calcule le total TTC des notes validées de chaque employé sur un mois,
     * trié par employé.
     */
    public List<Map<String, Object>> calculerRapportMensuel(int annee, int mois) {
        Map<String, Double> totaux = new TreeMap<>();
        for (Expense note : bdd.listerNotesDuMois(annee, mois)) {
            if (!ExpenseStatus.VALIDEE.name().equals(note.statut())) {
                continue;
            }
            double ttc = VatService.calculerTtc(note);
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

    /**
     * Calcule le total TTC des notes validées d'un employé sur un mois donné.
     * Renvoie 0 si l'employé n'a aucune note validée sur la période.
     *
     * @throws ExpenseNotFoundException si aucun employé ne porte cet identifiant
     */
    public double calculerTotalMensuelEmploye(int employeId, int annee, int mois) {
        if (!employeRepository.existsById((long) employeId)) {
            throw new ExpenseNotFoundException("Employé " + employeId + " introuvable.");
        }
        double total = 0.0;
        for (Expense note : bdd.listerNotesEmploye(employeId, annee, mois)) {
            if (ExpenseStatus.VALIDEE.name().equals(note.statut())) {
                total += VatService.calculerTtc(note);
            }
        }
        return Math.round(total * 100) / 100.0;
    }
}
