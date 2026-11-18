package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.dto.ReportLineDto;
import fr.alderanconseil.notafrais.mapper.ReportMapper;
import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.security.CurrentUser;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import org.springframework.stereotype.Service;

import java.util.Collection;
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
    private final ReportMapper mapper;
    private final ExpenseAuthorizationService autorisations;

    public ReportService(ExpenseRepository bdd, EmployeeRepository employeRepository, ReportMapper mapper,
                         ExpenseAuthorizationService autorisations) {
        this.bdd = bdd;
        this.employeRepository = employeRepository;
        this.mapper = mapper;
        this.autorisations = autorisations;
    }

    /**
     * Calcule le total TTC des notes validées de chaque employé sur un mois, trié par employé :
     * celles de son équipe pour un RH, toutes pour l'administrateur.
     */
    public List<ReportLineDto> calculerRapportMensuel(CurrentUser utilisateur, int annee, int mois) {
        Collection<Long> perimetre = utilisateur.estAdmin() ? null : autorisations.equipe(utilisateur);
        Map<String, Double> totaux = new TreeMap<>();
        for (Expense note : bdd.listerNotesDuMois(annee, mois)) {
            if (!ExpenseStatus.VALIDEE.name().equals(note.statut())
                    || (perimetre != null && !perimetre.contains(note.employeId()))) {
                continue;
            }
            double ttc = VatService.calculerTtc(note);
            totaux.merge(note.employe(), ttc, Double::sum);
        }
        return totaux.entrySet().stream()
                .map(total -> mapper.toDto(total.getKey(), Math.round(total.getValue() * 100) / 100.0))
                .toList();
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
