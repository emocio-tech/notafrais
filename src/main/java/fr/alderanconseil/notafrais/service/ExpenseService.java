package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.exception.UnknownMileageRateException;
import fr.alderanconseil.notafrais.exception.InvalidCategoryException;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.exception.MealCeilingExceededException;
import fr.alderanconseil.notafrais.model.MileageAllowance;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.SavedExpense;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Logique métier des notes de frais : consultation, création et suivi du statut.
 */
@Service
public class ExpenseService {

    private static final String CATEGORIE_TRANSPORT = "Transport";

    private final ExpenseRepository bdd;
    private final EmployeeRepository employeRepository;
    private final MileageAllowanceService serviceIndemnitesKm;

    @Value("${notafrais.plafond-repas-eur}")
    private double plafondRepas;

    public ExpenseService(ExpenseRepository bdd, EmployeeRepository employeRepository,
                          MileageAllowanceService serviceIndemnitesKm) {
        this.bdd = bdd;
        this.employeRepository = employeRepository;
        this.serviceIndemnitesKm = serviceIndemnitesKm;
    }

    /**
     * Liste les notes selon les filtres optionnels employé, mois et statut.
     */
    public List<Expense> listerNotes(Long employeId, String mois, String statut) {
        return bdd.listerNotes(employeId, mois, statut);
    }

    /**
     * Récupère une note par son identifiant.
     *
     * @throws ExpenseNotFoundException si aucune note ne porte cet identifiant
     */
    public Expense recupererNote(long noteId) {
        return bdd.recupererNote(noteId)
                .orElseThrow(() -> new ExpenseNotFoundException("Note " + noteId + " introuvable."));
    }

    /**
     * Enregistre une nouvelle note au statut SOUMISE.
     *
     * <p>Avec une distance, la note est un déplacement en voiture personnelle : elle doit
     * être de catégorie Transport, son montant HT est l'indemnité kilométrique calculée
     * selon la puissance fiscale du véhicule de l'employé (le montant saisi est ignoré).
     * Sans distance, le montant HT est obligatoire.
     *
     * @param montantHt  montant HT saisi, ignoré si une distance est fournie
     * @param distanceKm distance du déplacement en voiture personnelle, ou {@code null}
     * @throws InvalidCategoryException si la catégorie n'est pas reconnue, ou si une distance
     *                           accompagne une note qui n'est pas de transport
     * @throws ExpenseNotFoundException   si une distance est fournie pour un employé inconnu
     * @throws UnknownMileageRateException     si l'employé n'a pas de puissance fiscale renseignée
     * @throws BusinessException      si le montant HT manque sur une note sans distance
     * @throws MealCeilingExceededException    si une note de repas dépasse le plafond autorisé
     */
    public SavedExpense enregistrerNote(long employeId, String date, String categorie,
                                           String libelle, Double montantHt, Double distanceKm) {
        if (!VatService.estCategorieConnue(categorie)) {
            throw new InvalidCategoryException("Catégorie inconnue : " + categorie + ".");
        }
        if (distanceKm != null) {
            MileageAllowance indemnite = calculerIndemniteDeplacement(employeId, categorie, distanceKm);
            long id = bdd.enregistrerNote(employeId, date, categorie, libelle, indemnite.indemnite(), distanceKm);
            return new SavedExpense(id, indemnite);
        }
        if (montantHt == null) {
            throw new BusinessException("Le montant HT est obligatoire, sauf pour un déplacement en voiture "
                    + "personnelle (renseigner alors la distance).");
        }
        if (depassePlafondRepas(categorie, montantHt)) {
            throw new MealCeilingExceededException(String.format(java.util.Locale.FRENCH,
                    "Le montant dépasse le plafond repas (%.2f €).", plafondRepas));
        }
        return new SavedExpense(bdd.enregistrerNote(employeId, date, categorie, libelle, montantHt, null), null);
    }

    private MileageAllowance calculerIndemniteDeplacement(long employeId, String categorie, double distanceKm) {
        if (!CATEGORIE_TRANSPORT.equalsIgnoreCase(categorie)) {
            throw new InvalidCategoryException("Une distance ne peut être saisie que sur une note de catégorie "
                    + CATEGORIE_TRANSPORT + ".");
        }
        return calculerIndemniteEmploye(employeId, distanceKm);
    }

    /**
     * Calcule l'indemnité kilométrique d'un déplacement d'un employé, selon la puissance
     * fiscale de son véhicule.
     *
     * @throws ExpenseNotFoundException si aucun employé ne porte cet identifiant
     * @throws UnknownMileageRateException   si l'employé n'a pas de puissance fiscale renseignée
     * @throws BusinessException    si la distance est négative
     */
    public MileageAllowance calculerIndemniteEmploye(long employeId, double distanceKm) {
        if (!employeRepository.existsById(employeId)) {
            throw new ExpenseNotFoundException("Employé " + employeId + " introuvable.");
        }
        int puissanceFiscale = employeRepository.recupererPuissanceFiscale(employeId)
                .orElseThrow(() -> new UnknownMileageRateException("Aucune puissance fiscale renseignée pour l'employé "
                        + employeId + " : impossible de calculer l'indemnité kilométrique."));
        return serviceIndemnitesKm.calculerIndemnite(puissanceFiscale, distanceKm);
    }

    /**
     * Modifie le statut d'une note.
     */
    public void changerStatutNote(long noteId, String statut) {
        bdd.changerStatutNote(noteId, statut);
    }

    /**
     * Liste les employés (identifiant et nom complet) pour les formulaires.
     */
    public List<Map<String, Object>> listerEmployes() {
        return employeRepository.listerEmployes();
    }

    /**
     * Liste les employés pour le formulaire de saisie, avec pour ceux qui ont une
     * puissance fiscale renseignée le barème kilométrique applicable : puissance
     * retenue, taux au km et éventuel ajustement de puissance.
     */
    public List<Map<String, Object>> listerEmployesPourSaisie() {
        List<Map<String, Object>> employes = employeRepository.listerEmployes();
        for (Map<String, Object> employe : employes) {
            if (employe.get("puissance_fiscale") instanceof Number puissance) {
                MileageAllowance bareme = serviceIndemnitesKm.calculerIndemnite(puissance.intValue(), 0);
                employe.put("puissanceFiscale", bareme.puissanceFiscale());
                employe.put("puissanceRetenue", bareme.puissanceRetenue());
                employe.put("tauxKm", bareme.tauxKm());
            }
        }
        return employes;
    }

    /**
     * Indique si une note de restaurant dépasse le plafond de remboursement des repas.
     */
    public boolean depassePlafondRepas(String categorie, double montantHt) {
        return "Restaurant".equals(categorie)
                && VatService.calculerTtc(montantHt, categorie) > plafondRepas;
    }

    /**
     * Récupère le plafond de remboursement des frais de repas (en euros).
     */
    public double recupererPlafondRepas() {
        return plafondRepas;
    }
}
