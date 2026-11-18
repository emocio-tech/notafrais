package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.dto.EmployeeDto;
import fr.alderanconseil.notafrais.dto.EmployeeFormDto;
import fr.alderanconseil.notafrais.dto.ExpenseDto;
import fr.alderanconseil.notafrais.dto.ExpenseRequestDto;
import fr.alderanconseil.notafrais.dto.MileageAllowanceDto;
import fr.alderanconseil.notafrais.dto.SavedExpenseDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.exception.InvalidCategoryException;
import fr.alderanconseil.notafrais.exception.MealCeilingExceededException;
import fr.alderanconseil.notafrais.exception.UnknownMileageRateException;
import fr.alderanconseil.notafrais.mapper.EmployeeMapper;
import fr.alderanconseil.notafrais.mapper.ExpenseMapper;
import fr.alderanconseil.notafrais.mapper.MileageAllowanceMapper;
import fr.alderanconseil.notafrais.model.MileageAllowance;
import fr.alderanconseil.notafrais.model.SavedExpense;
import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.repository.projection.EmployeeSummary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Logique métier des notes de frais : consultation, création et suivi du statut.
 * Les méthodes appelées par les controllers renvoient des DTO.
 */
@Service
public class ExpenseService {

    private static final String CATEGORIE_TRANSPORT = "Transport";

    private final ExpenseRepository bdd;
    private final EmployeeRepository employeRepository;
    private final MileageAllowanceService serviceIndemnitesKm;
    private final ExpenseMapper expenseMapper;
    private final EmployeeMapper employeeMapper;
    private final MileageAllowanceMapper mileageAllowanceMapper;

    @Value("${notafrais.plafond-repas-eur}")
    private double plafondRepas;

    public ExpenseService(ExpenseRepository bdd, EmployeeRepository employeRepository,
                          MileageAllowanceService serviceIndemnitesKm, ExpenseMapper expenseMapper,
                          EmployeeMapper employeeMapper, MileageAllowanceMapper mileageAllowanceMapper) {
        this.bdd = bdd;
        this.employeRepository = employeRepository;
        this.serviceIndemnitesKm = serviceIndemnitesKm;
        this.expenseMapper = expenseMapper;
        this.employeeMapper = employeeMapper;
        this.mileageAllowanceMapper = mileageAllowanceMapper;
    }

    /**
     * Liste les notes selon les filtres optionnels employé, mois et statut.
     */
    public List<ExpenseDto> listerNotes(Long employeId, String mois, String statut) {
        return expenseMapper.toDtos(bdd.listerNotes(employeId, mois, statut));
    }

    /**
     * Récupère une note par son identifiant.
     *
     * @throws ExpenseNotFoundException si aucune note ne porte cet identifiant
     */
    public ExpenseDto recupererNote(long noteId) {
        return expenseMapper.toDto(bdd.recupererNote(noteId)
                .orElseThrow(() -> new ExpenseNotFoundException("Note " + noteId + " introuvable.")));
    }

    /**
     * Enregistre une nouvelle note au statut SOUMISE.
     *
     * <p>Avec une distance, la note est un déplacement en voiture personnelle : elle doit
     * être de catégorie Transport, son montant HT est l'indemnité kilométrique calculée
     * selon la puissance fiscale du véhicule de l'employé (le montant saisi est ignoré).
     * Sans distance, le montant HT est obligatoire.
     *
     * @throws InvalidCategoryException     si la catégorie n'est pas reconnue, ou si une distance
     *                                      accompagne une note qui n'est pas de transport
     * @throws ExpenseNotFoundException     si une distance est fournie pour un employé inconnu
     * @throws UnknownMileageRateException  si l'employé n'a pas de puissance fiscale renseignée
     * @throws BusinessException            si le montant HT manque sur une note sans distance
     * @throws MealCeilingExceededException si une note de repas dépasse le plafond autorisé
     */
    public SavedExpenseDto enregistrerNote(ExpenseRequestDto requete) {
        long employeId = requete.employeId();
        String categorie = requete.categorie();
        Double montantHt = requete.montantHt();
        Double distanceKm = requete.distanceKm();
        if (!VatService.estCategorieConnue(categorie)) {
            throw new InvalidCategoryException("Catégorie inconnue : " + categorie + ".");
        }
        if (distanceKm != null) {
            MileageAllowance indemnite = calculerIndemniteDeplacement(employeId, categorie, distanceKm);
            long id = bdd.enregistrerNote(employeId, requete.date(), categorie, requete.libelle(),
                    indemnite.indemnite(), distanceKm);
            return expenseMapper.toDto(new SavedExpense(id, indemnite));
        }
        if (montantHt == null) {
            throw new BusinessException("Le montant HT est obligatoire, sauf pour un déplacement en voiture "
                    + "personnelle (renseigner alors la distance).");
        }
        if (depassePlafondRepas(categorie, montantHt)) {
            throw new MealCeilingExceededException(String.format(java.util.Locale.FRENCH,
                    "Le montant dépasse le plafond repas (%.2f €).", plafondRepas));
        }
        long id = bdd.enregistrerNote(employeId, requete.date(), categorie, requete.libelle(), montantHt, null);
        return expenseMapper.toDto(new SavedExpense(id, null));
    }

    private MileageAllowance calculerIndemniteDeplacement(long employeId, String categorie, double distanceKm) {
        if (!CATEGORIE_TRANSPORT.equalsIgnoreCase(categorie)) {
            throw new InvalidCategoryException("Une distance ne peut être saisie que sur une note de catégorie "
                    + CATEGORIE_TRANSPORT + ".");
        }
        return calculerIndemniteEmploye(employeId, distanceKm);
    }

    /**
     * Simule l'indemnité kilométrique d'un déplacement d'un employé, selon la puissance
     * fiscale de son véhicule (affichage à la volée dans le formulaire de saisie).
     *
     * @throws ExpenseNotFoundException    si aucun employé ne porte cet identifiant
     * @throws UnknownMileageRateException si l'employé n'a pas de puissance fiscale renseignée
     * @throws BusinessException           si la distance est négative
     */
    public MileageAllowanceDto simulerIndemniteEmploye(long employeId, double distanceKm) {
        return mileageAllowanceMapper.toDto(calculerIndemniteEmploye(employeId, distanceKm));
    }

    private MileageAllowance calculerIndemniteEmploye(long employeId, double distanceKm) {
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
    public List<EmployeeDto> listerEmployes() {
        return employeeMapper.toDtos(employeRepository.listerEmployes());
    }

    /**
     * Liste les employés pour le formulaire de saisie, avec pour ceux qui ont une
     * puissance fiscale renseignée le barème kilométrique applicable : puissance
     * retenue et taux au km.
     */
    public List<EmployeeFormDto> listerEmployesPourSaisie() {
        return employeRepository.listerEmployes().stream()
                .map(employe -> employeeMapper.toFormDto(employe, bareme(employe)))
                .toList();
    }

    private MileageAllowance bareme(EmployeeSummary employe) {
        Integer puissance = employe.getPuissanceFiscale();
        return puissance == null ? null : serviceIndemnitesKm.calculerIndemnite(puissance, 0);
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
