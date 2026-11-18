package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Locale;

/**
 * Génération de l'export CSV mensuel des notes de frais validées.
 */
@Service
public class ExportService {

    /** distance_km n'est renseignée que pour les indemnités kilométriques. */
    private static final String ENTETE = "id;date;employe;categorie;libelle;montant_ht;tva;ttc;distance_km";

    private final ExpenseRepository bdd;
    private final ExpenseAuthorizationService autorisations;

    public ExportService(ExpenseRepository bdd, ExpenseAuthorizationService autorisations) {
        this.bdd = bdd;
        this.autorisations = autorisations;
    }

    /**
     * Génère le CSV des notes validées d'un mois donné (séparateur point-virgule) :
     * celles de son équipe pour un RH, toutes pour l'administrateur.
     */
    public String genererExportMensuel(CurrentUser utilisateur, int annee, int mois) {
        Collection<Long> perimetre = utilisateur.estAdmin() ? null : autorisations.equipe(utilisateur);
        StringBuilder csv = new StringBuilder(ENTETE).append('\n');
        for (Expense note : bdd.listerNotesDuMois(annee, mois)) {
            if (!ExpenseStatus.VALIDEE.name().equals(note.statut())
                    || (perimetre != null && !perimetre.contains(note.employeId()))) {
                continue;
            }
            double ttc = VatService.calculerTtc(note);
            double tva = Math.round((ttc - note.montantHt()) * 100) / 100.0;
            csv.append(note.id()).append(';')
                    .append(note.date()).append(';')
                    .append(note.employe()).append(';')
                    .append(note.categorie()).append(';')
                    .append(note.libelle()).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", note.montantHt())).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", tva)).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", ttc)).append(';')
                    .append(note.estIndemniteKm() ? String.format(Locale.ROOT, "%.1f", note.distanceKm()) : "")
                    .append('\n');
        }
        return csv.toString();
    }
}
