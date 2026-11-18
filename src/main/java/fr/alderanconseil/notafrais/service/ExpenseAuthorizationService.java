package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.dto.ExpensePermissionsDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.exception.ForbiddenOperationException;
import fr.alderanconseil.notafrais.model.ExpenseView;
import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import fr.alderanconseil.notafrais.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Règles d'accès aux notes de frais, selon le rôle et le rattachement RH :
 * <ul>
 *     <li>un employé voit et saisit uniquement ses propres notes ;</li>
 *     <li>un RH voit aussi les notes des employés qui lui sont rattachés, et lui seul les valide
 *     ou les refuse ; il ne décide jamais sur ses propres notes, validées par son propre RH ;</li>
 *     <li>un administrateur a toutes les permissions.</li>
 * </ul>
 * Chaque refus lève une {@link ForbiddenOperationException} dont le message explique la règle.
 */
@Service
public class ExpenseAuthorizationService {

    private final EmployeeRepository employes;

    public ExpenseAuthorizationService(EmployeeRepository employes) {
        this.employes = employes;
    }

    /**
     * Vue de la liste à afficher : celle demandée si l'utilisateur y a droit, sinon une erreur ;
     * par défaut « toutes les notes » pour un administrateur, « mes notes » pour les autres.
     */
    public ExpenseView resoudreVue(CurrentUser utilisateur, String code) {
        ExpenseView demandee = ExpenseView.depuisCode(code);
        if (demandee == null) {
            return utilisateur.estAdmin() ? ExpenseView.TOUTES : ExpenseView.MES_NOTES;
        }
        if (demandee == ExpenseView.TOUTES && !utilisateur.estAdmin()) {
            throw new ForbiddenOperationException("Seul un administrateur voit toutes les notes de frais.");
        }
        if (demandee == ExpenseView.EQUIPE && !utilisateur.aAuMoins(Role.ROLE_RH)) {
            throw new ForbiddenOperationException("Seul un RH voit les notes de frais d'une équipe.");
        }
        return demandee;
    }

    /**
     * Auteurs dont les notes figurent dans la vue, ou {@code null} pour toutes les notes.
     */
    public Collection<Long> auteursDeLaVue(CurrentUser utilisateur, ExpenseView vue) {
        return switch (vue) {
            case MES_NOTES -> utilisateur.employeId() == null ? List.of() : List.of(utilisateur.employeId());
            case EQUIPE -> equipe(utilisateur);
            case TOUTES -> null;
        };
    }

    /**
     * Employés rattachés à l'utilisateur en tant que RH (vide s'il n'est pas RH).
     */
    public List<Long> equipe(CurrentUser utilisateur) {
        if (utilisateur.employeId() == null || !utilisateur.aAuMoins(Role.ROLE_RH)) {
            return List.of();
        }
        return employes.listerIdsEquipe(utilisateur.employeId());
    }

    /**
     * Auteurs dont l'utilisateur peut voir les notes, ou {@code null} pour un administrateur (tous).
     */
    public Set<Long> auteursVisibles(CurrentUser utilisateur) {
        if (utilisateur.estAdmin()) {
            return null;
        }
        Set<Long> auteurs = new LinkedHashSet<>();
        if (utilisateur.employeId() != null) {
            auteurs.add(utilisateur.employeId());
            auteurs.addAll(equipe(utilisateur));
        }
        return auteurs;
    }

    /**
     * Vérifie que l'utilisateur peut consulter une note de l'auteur donné.
     *
     * @throws ForbiddenOperationException si la note n'est ni à lui ni à un membre de son équipe
     */
    public void verifierLecture(CurrentUser utilisateur, long auteurId) {
        if (!peutLire(utilisateur, auteurId)) {
            throw new ForbiddenOperationException("Vous n'avez pas accès à cette note de frais : elle n'est ni à vous "
                    + "ni à un employé qui vous est rattaché.");
        }
    }

    /**
     * Vérifie que l'utilisateur peut calculer une indemnité kilométrique pour cet employé
     * (lui-même, un membre de son équipe, ou tout employé pour un administrateur).
     *
     * @throws ForbiddenOperationException sinon
     */
    public void verifierAccesEmploye(CurrentUser utilisateur, long employeId) {
        if (!peutLire(utilisateur, employeId)) {
            throw new ForbiddenOperationException("Vous ne pouvez calculer une indemnité que pour vous-même "
                    + "ou pour un employé qui vous est rattaché.");
        }
    }

    /**
     * Droits de l'utilisateur sur une note de l'auteur donné, pour la page de détail.
     */
    public ExpensePermissionsDto permissions(CurrentUser utilisateur, long auteurId) {
        Long rhId = employes.recupererRhId(auteurId).orElse(null);
        String validateur = rhId == null ? null : employes.recupererNomComplet(rhId).orElse(null);
        if (peutDecider(utilisateur, auteurId, rhId)) {
            return new ExpensePermissionsDto(true, validateur, null);
        }
        return new ExpensePermissionsDto(false, validateur, motifSansDecision(utilisateur, auteurId, validateur));
    }

    /**
     * Vérifie que l'utilisateur peut valider, refuser ou remettre en attente une note de l'auteur donné.
     *
     * @throws ForbiddenOperationException si l'utilisateur n'est pas le RH de l'auteur
     *                                     (en particulier s'il est l'auteur)
     */
    public void verifierDecision(CurrentUser utilisateur, long auteurId) {
        Long rhId = employes.recupererRhId(auteurId).orElse(null);
        if (!peutDecider(utilisateur, auteurId, rhId)) {
            String validateur = rhId == null ? null : employes.recupererNomComplet(rhId).orElse(null);
            throw new ForbiddenOperationException(motifSansDecision(utilisateur, auteurId, validateur));
        }
    }

    /**
     * Auteur d'une nouvelle note : l'utilisateur lui-même, ou l'employé choisi par un administrateur.
     *
     * @throws ForbiddenOperationException si un non-administrateur saisit pour quelqu'un d'autre,
     *                                     ou si son compte n'est lié à aucune fiche employé
     * @throws BusinessException           si un administrateur ne choisit pas d'employé
     */
    public long auteurPourCreation(CurrentUser utilisateur, Long employeIdDemande) {
        if (utilisateur.estAdmin()) {
            if (employeIdDemande == null) {
                throw new BusinessException("Choisissez l'employé concerné par la note.");
            }
            return employeIdDemande;
        }
        if (utilisateur.employeId() == null) {
            throw new ForbiddenOperationException("Votre compte n'est lié à aucune fiche employé : "
                    + "contactez un administrateur.");
        }
        if (employeIdDemande != null && !employeIdDemande.equals(utilisateur.employeId())) {
            throw new ForbiddenOperationException("Vous ne pouvez saisir que vos propres notes de frais.");
        }
        return utilisateur.employeId();
    }

    private boolean peutLire(CurrentUser utilisateur, long auteurId) {
        if (utilisateur.estAdmin() || Objects.equals(utilisateur.employeId(), auteurId)) {
            return true;
        }
        return utilisateur.employeId() != null && utilisateur.aAuMoins(Role.ROLE_RH)
                && Objects.equals(employes.recupererRhId(auteurId).orElse(null), utilisateur.employeId());
    }

    private static boolean peutDecider(CurrentUser utilisateur, long auteurId, Long rhIdDeLAuteur) {
        if (utilisateur.estAdmin()) {
            return true;
        }
        return utilisateur.aAuMoins(Role.ROLE_RH)
                && utilisateur.employeId() != null
                && utilisateur.employeId() != auteurId
                && Objects.equals(rhIdDeLAuteur, utilisateur.employeId());
    }

    private static String motifSansDecision(CurrentUser utilisateur, long auteurId, String validateur) {
        boolean saPropreNote = Objects.equals(utilisateur.employeId(), auteurId);
        if (saPropreNote && utilisateur.aAuMoins(Role.ROLE_RH)) {
            return "Un RH ne peut pas valider ses propres notes de frais : elles sont validées par son RH"
                    + (validateur == null ? "." : " (" + validateur + ").");
        }
        if (saPropreNote) {
            return validateur == null
                    ? "Aucun RH ne vous est rattaché : seul un administrateur peut valider vos notes."
                    : "Vos notes de frais sont validées par votre RH, " + validateur + ".";
        }
        return "Seul le RH de l'auteur" + (validateur == null ? "" : " (" + validateur + ")")
                + " peut valider ou refuser cette note.";
    }
}
