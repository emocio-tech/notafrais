package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.dto.EmployeeDto;
import fr.alderanconseil.notafrais.dto.EmployeeFormDto;
import fr.alderanconseil.notafrais.dto.ExpenseDto;
import fr.alderanconseil.notafrais.dto.ExpensePermissionsDto;
import fr.alderanconseil.notafrais.dto.ExpenseRequestDto;
import fr.alderanconseil.notafrais.dto.MileageAllowanceDto;
import fr.alderanconseil.notafrais.dto.SavedExpenseDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.exception.ForbiddenOperationException;
import fr.alderanconseil.notafrais.exception.InvalidCategoryException;
import fr.alderanconseil.notafrais.exception.MealCeilingExceededException;
import fr.alderanconseil.notafrais.exception.UnknownMileageRateException;
import fr.alderanconseil.notafrais.mapper.EmployeeMapper;
import fr.alderanconseil.notafrais.mapper.ExpenseMapper;
import fr.alderanconseil.notafrais.mapper.MileageAllowanceMapper;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.model.ExpenseView;
import fr.alderanconseil.notafrais.model.MileageAllowance;
import fr.alderanconseil.notafrais.model.SavedExpense;
import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import fr.alderanconseil.notafrais.repository.projection.EmployeeSummary;
import fr.alderanconseil.notafrais.security.CurrentUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Logique métier des notes de frais : consultation, création et suivi du statut.
 * Les méthodes appelées par les controllers reçoivent l'utilisateur connecté, appliquent
 * les règles d'accès de {@link ExpenseAuthorizationService} et renvoient des DTO.
 */
@Service
public class ExpenseService {

    private static final String CATEGORIE_TRANSPORT = "Transport";

    private final ExpenseRepository bdd;
    private final EmployeeRepository employeRepository;
    private final MileageAllowanceService serviceIndemnitesKm;
    private final ExpenseAuthorizationService autorisations;
    private final ExpenseMapper expenseMapper;
    private final EmployeeMapper employeeMapper;
    private final MileageAllowanceMapper mileageAllowanceMapper;

    @Value("${notafrais.plafond-repas-eur}")
    private double plafondRepas;

    public ExpenseService(ExpenseRepository bdd, EmployeeRepository employeRepository,
                          MileageAllowanceService serviceIndemnitesKm, ExpenseAuthorizationService autorisations,
                          ExpenseMapper expenseMapper, EmployeeMapper employeeMapper,
                          MileageAllowanceMapper mileageAllowanceMapper) {
        this.bdd = bdd;
        this.employeRepository = employeRepository;
        this.serviceIndemnitesKm = serviceIndemnitesKm;
        this.autorisations = autorisations;
        this.expenseMapper = expenseMapper;
        this.employeeMapper = employeeMapper;
        this.mileageAllowanceMapper = mileageAllowanceMapper;
    }

    /**
     * Vue de la liste à afficher pour l'utilisateur (voir {@link ExpenseAuthorizationService#resoudreVue}).
     */
    public ExpenseView resoudreVue(CurrentUser utilisateur, String code) {
        return autorisations.resoudreVue(utilisateur, code);
    }

    /**
     * Liste les notes de la vue, selon les filtres optionnels employé, mois et statut.
     */
    public List<ExpenseDto> listerNotes(CurrentUser utilisateur, ExpenseView vue, Long employeId,
                                        String mois, String statut) {
        return expenseMapper.toDtos(bdd.listerNotes(employeId, mois, statut,
                autorisations.auteursDeLaVue(utilisateur, vue)));
    }

    /**
     * Récupère une note par son identifiant.
     *
     * @throws ExpenseNotFoundException    si aucune note ne porte cet identifiant
     * @throws ForbiddenOperationException si la note n'est pas visible par l'utilisateur
     */
    public ExpenseDto recupererNote(CurrentUser utilisateur, long noteId) {
        Expense note = charger(noteId);
        autorisations.verifierLecture(utilisateur, note.employeId());
        return expenseMapper.toDto(note);
    }

    /**
     * Droits de l'utilisateur sur une note : peut-il la valider ou la refuser, et sinon pourquoi.
     *
     * @throws ExpenseNotFoundException    si aucune note ne porte cet identifiant
     * @throws ForbiddenOperationException si la note n'est pas visible par l'utilisateur
     */
    public ExpensePermissionsDto permissions(CurrentUser utilisateur, long noteId) {
        Expense note = charger(noteId);
        autorisations.verifierLecture(utilisateur, note.employeId());
        return autorisations.permissions(utilisateur, note.employeId());
    }

    private Expense charger(long noteId) {
        return bdd.recupererNote(noteId)
                .orElseThrow(() -> new ExpenseNotFoundException("Note " + noteId + " introuvable."));
    }

    /**
     * Enregistre une nouvelle note au statut SOUMISE, pour l'utilisateur lui-même
     * (ou pour l'employé choisi, si l'utilisateur est administrateur).
     *
     * <p>Avec une distance, la note est un déplacement en voiture personnelle : elle doit
     * être de catégorie Transport, son montant HT est l'indemnité kilométrique calculée
     * selon la puissance fiscale du véhicule de l'employé (le montant saisi est ignoré).
     * Sans distance, le montant HT est obligatoire.
     *
     * @throws ForbiddenOperationException  si un non-administrateur saisit pour quelqu'un d'autre
     * @throws InvalidCategoryException     si la catégorie n'est pas reconnue, ou si une distance
     *                                      accompagne une note qui n'est pas de transport
     * @throws ExpenseNotFoundException     si une distance est fournie pour un employé inconnu
     * @throws UnknownMileageRateException  si l'employé n'a pas de puissance fiscale renseignée
     * @throws BusinessException            si le montant HT manque sur une note sans distance
     * @throws MealCeilingExceededException si une note de repas dépasse le plafond autorisé
     */
    public SavedExpenseDto enregistrerNote(CurrentUser utilisateur, ExpenseRequestDto requete) {
        long employeId = autorisations.auteurPourCreation(utilisateur, requete.employeId());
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
     * @throws ForbiddenOperationException si l'employé n'est ni l'utilisateur ni un membre de son équipe
     * @throws ExpenseNotFoundException    si aucun employé ne porte cet identifiant
     * @throws UnknownMileageRateException si l'employé n'a pas de puissance fiscale renseignée
     * @throws BusinessException           si la distance est négative
     */
    public MileageAllowanceDto simulerIndemniteEmploye(CurrentUser utilisateur, long employeId, double distanceKm) {
        autorisations.verifierAccesEmploye(utilisateur, employeId);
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
     * Modifie le statut d'une note : réservé au RH de son auteur (jamais l'auteur lui-même)
     * et à l'administrateur.
     *
     * @throws ExpenseNotFoundException    si aucune note ne porte cet identifiant
     * @throws ForbiddenOperationException si l'utilisateur n'est pas le RH de l'auteur
     */
    public void changerStatutNote(CurrentUser utilisateur, long noteId, ExpenseStatus statut) {
        Expense note = charger(noteId);
        autorisations.verifierDecision(utilisateur, note.employeId());
        bdd.changerStatutNote(noteId, statut.name());
    }

    /**
     * Employés proposés dans le filtre de la liste : l'équipe d'un RH, tous pour l'administrateur,
     * aucun pour « mes notes ».
     */
    public List<EmployeeDto> listerEmployes(CurrentUser utilisateur, ExpenseView vue) {
        return switch (vue) {
            case MES_NOTES -> List.of();
            case EQUIPE -> utilisateur.employeId() == null ? List.of()
                    : employeeMapper.toDtos(employeRepository.listerEquipe(utilisateur.employeId()));
            case TOUTES -> employeeMapper.toDtos(employeRepository.listerEmployes());
        };
    }

    /**
     * Employés pour lesquels l'utilisateur peut saisir une note (lui-même, ou tous pour
     * l'administrateur), avec pour ceux qui ont une puissance fiscale renseignée le barème
     * kilométrique applicable : puissance retenue et taux au km.
     */
    public List<EmployeeFormDto> listerEmployesPourSaisie(CurrentUser utilisateur) {
        return employeRepository.listerEmployes().stream()
                .filter(employe -> utilisateur.estAdmin() || Objects.equals(employe.getId(), utilisateur.employeId()))
                .map(employe -> employeeMapper.toFormDto(employe, bareme(employe)))
                .toList();
    }

    private MileageAllowance bareme(EmployeeSummary employe) {
        Integer puissance = employe.getPuissanceFiscale();
        return puissance == null ? null : serviceIndemnitesKm.calculerIndemnite(puissance, 0);
    }

    /**
     * Nombre de notes de l'équipe d'un RH en attente de sa décision (0 pour les autres rôles).
     */
    public long compterNotesAValider(CurrentUser utilisateur) {
        List<Long> equipe = autorisations.equipe(utilisateur);
        return equipe.isEmpty() ? 0 : bdd.countByEmployeIdInAndStatut(equipe, ExpenseStatus.SOUMISE.name());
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
