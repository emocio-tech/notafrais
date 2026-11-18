package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.dto.AccountDto;
import fr.alderanconseil.notafrais.dto.CreateAccountRequestDto;
import fr.alderanconseil.notafrais.dto.CurrentUserDto;
import fr.alderanconseil.notafrais.dto.EmployeeDto;
import fr.alderanconseil.notafrais.dto.PasswordChangeRequestDto;
import fr.alderanconseil.notafrais.dto.RoleDto;
import fr.alderanconseil.notafrais.dto.UpdateAccountRequestDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.exception.ExpenseNotFoundException;
import fr.alderanconseil.notafrais.exception.ForbiddenOperationException;
import fr.alderanconseil.notafrais.mapper.AccountMapper;
import fr.alderanconseil.notafrais.mapper.EmployeeMapper;
import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.model.entity.AccountEntity;
import fr.alderanconseil.notafrais.model.entity.EmployeeEntity;
import fr.alderanconseil.notafrais.repository.AccountRepository;
import fr.alderanconseil.notafrais.repository.EmployeeRepository;
import fr.alderanconseil.notafrais.security.CurrentUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Comptes de connexion : profil de l'utilisateur connecté, changement de mot de passe,
 * et gestion des comptes par l'administrateur (rôle, fiche employé liée, RH de cette fiche).
 */
@Service
public class AccountService {

    /** Longueur minimale d'un mot de passe. */
    static final int LONGUEUR_MIN_MOT_DE_PASSE = 10;

    private final AccountRepository comptes;
    private final EmployeeRepository employes;
    private final ExpenseService serviceNotes;
    private final PasswordEncoder encodeur;
    private final AccountMapper accountMapper;
    private final EmployeeMapper employeeMapper;

    public AccountService(AccountRepository comptes, EmployeeRepository employes, ExpenseService serviceNotes,
                          PasswordEncoder encodeur, AccountMapper accountMapper, EmployeeMapper employeeMapper) {
        this.comptes = comptes;
        this.employes = employes;
        this.serviceNotes = serviceNotes;
        this.encodeur = encodeur;
        this.accountMapper = accountMapper;
        this.employeeMapper = employeeMapper;
    }

    /**
     * Utilisateur connecté pour les pages : nom, rôle, RH qui valide ses notes et,
     * pour un RH, nombre de notes de son équipe en attente.
     */
    public CurrentUserDto profil(CurrentUser utilisateur) {
        String rhNom = utilisateur.employeId() == null ? null
                : employes.recupererRhId(utilisateur.employeId()).flatMap(employes::recupererNomComplet).orElse(null);
        return accountMapper.toDto(utilisateur, rhNom, serviceNotes.compterNotesAValider(utilisateur));
    }

    /**
     * Change le mot de passe de l'utilisateur connecté.
     *
     * @throws BusinessException si l'ancien mot de passe est faux, le nouveau trop court,
     *                           ou la confirmation différente
     */
    @Transactional
    public void changerMotDePasse(CurrentUser utilisateur, PasswordChangeRequestDto requete) {
        AccountEntity compte = comptes.findById(utilisateur.compteId()).orElseThrow();
        String ancien = requete.ancienMotDePasse() == null ? "" : requete.ancienMotDePasse();
        if (!encodeur.matches(ancien, compte.getMotDePasse())) {
            throw new BusinessException("L'ancien mot de passe est incorrect.");
        }
        verifierMotDePasse(requete.nouveauMotDePasse());
        if (!requete.nouveauMotDePasse().equals(requete.confirmation())) {
            throw new BusinessException("La confirmation ne correspond pas au nouveau mot de passe.");
        }
        compte.setMotDePasse(encodeur.encode(requete.nouveauMotDePasse()));
        comptes.save(compte);
    }

    /**
     * Comptes triés par email, avec employé lié et RH.
     */
    public List<AccountDto> listerComptes() {
        return accountMapper.toDtos(comptes.listerComptes());
    }

    /**
     * Rôles proposés à l'administrateur, du moins au plus étendu.
     */
    public List<RoleDto> listerRoles() {
        return accountMapper.toRoleDtos(Arrays.asList(Role.values()));
    }

    /**
     * Toutes les fiches employé, pour lier un compte.
     */
    public List<EmployeeDto> listerEmployes() {
        return employeeMapper.toDtos(employes.listerEmployes());
    }

    /**
     * Employés ayant un compte RH, pour choisir le RH d'un employé.
     */
    public List<EmployeeDto> listerRh() {
        return employeeMapper.toDtos(employes.listerParRole(Role.ROLE_RH));
    }

    /**
     * Crée un compte (administrateur).
     *
     * @throws BusinessException si l'email est invalide ou déjà pris, le mot de passe trop court,
     *                           ou le rattachement employé / RH incohérent
     */
    @Transactional
    public void creer(CreateAccountRequestDto requete) {
        String email = AuthService.normaliser(requete.email());
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new BusinessException("Adresse email invalide : " + requete.email() + ".");
        }
        if (comptes.existsByEmail(email)) {
            throw new BusinessException("Un compte existe déjà pour " + email + ".");
        }
        verifierMotDePasse(requete.motDePasse());
        Role role = role(requete.role());
        verifierLienEmploye(null, role, requete.employeId());
        appliquerRh(requete.employeId(), requete.rhId());
        comptes.save(new AccountEntity(email, encodeur.encode(requete.motDePasse()), role, requete.employeId()));
    }

    /**
     * Modifie le rôle d'un compte, sa fiche employé liée et le RH de cette fiche (administrateur).
     *
     * @throws ForbiddenOperationException si l'administrateur retire son propre rôle d'administrateur
     * @throws BusinessException           si un RH qui a encore une équipe perd son rôle ou sa fiche,
     *                                     ou si le rattachement employé / RH est incohérent
     */
    @Transactional
    public void modifier(CurrentUser administrateur, long compteId, UpdateAccountRequestDto requete) {
        AccountEntity compte = comptes.findById(compteId)
                .orElseThrow(() -> new ExpenseNotFoundException("Compte " + compteId + " introuvable."));
        Role role = role(requete.role());
        if (compte.getId() == administrateur.compteId() && role != Role.ROLE_ADMIN) {
            throw new ForbiddenOperationException("Vous ne pouvez pas retirer votre propre rôle d'administrateur.");
        }
        verifierEquipeOrpheline(compte, role, requete.employeId());
        verifierLienEmploye(compte.getId(), role, requete.employeId());
        appliquerRh(requete.employeId(), requete.rhId());
        compte.setRole(role);
        compte.setEmployeId(requete.employeId());
        comptes.save(compte);
    }

    /**
     * Un RH qui a encore des employés rattachés ne peut ni perdre son rôle ni changer de fiche :
     * ses employés n'auraient plus personne pour valider leurs notes.
     */
    private void verifierEquipeOrpheline(AccountEntity compte, Role nouveauRole, Long nouvelleFiche) {
        Long fiche = compte.getEmployeId();
        if (compte.getRole() != Role.ROLE_RH || fiche == null) {
            return;
        }
        if (nouveauRole == Role.ROLE_RH && Objects.equals(fiche, nouvelleFiche)) {
            return;
        }
        long equipe = employes.countByRhId(fiche);
        if (equipe > 0) {
            String nom = employes.recupererNomComplet(fiche).orElse(compte.getEmail());
            throw new BusinessException(nom + " a encore " + equipe + (equipe > 1 ? " employés rattachés" : " employé rattaché")
                    + " : rattachez-les à un autre RH avant de changer son rôle ou sa fiche.");
        }
    }

    private void verifierLienEmploye(Long compteId, Role role, Long employeId) {
        if (employeId == null) {
            if (role == Role.ROLE_EMPLOYEE || role == Role.ROLE_RH) {
                throw new BusinessException("Un compte employé ou RH doit être lié à une fiche employé.");
            }
            return;
        }
        if (!employes.existsById(employeId)) {
            throw new ExpenseNotFoundException("Employé " + employeId + " introuvable.");
        }
        comptes.findByEmployeId(employeId)
                .filter(autre -> !autre.getId().equals(compteId))
                .ifPresent(autre -> {
                    throw new BusinessException("Cette fiche employé est déjà liée au compte " + autre.getEmail() + ".");
                });
    }

    /**
     * Rattache la fiche employé au RH choisi (ou la détache si {@code rhId} est nul).
     */
    private void appliquerRh(Long employeId, Long rhId) {
        if (employeId == null) {
            return;
        }
        if (rhId != null) {
            if (rhId.equals(employeId)) {
                throw new BusinessException("Une personne ne peut pas être son propre RH : choisissez un autre RH.");
            }
            boolean estRh = comptes.findByEmployeId(rhId).map(c -> c.getRole() == Role.ROLE_RH).orElse(false);
            if (!estRh) {
                throw new BusinessException("Le RH choisi doit avoir un compte avec le rôle RH.");
            }
        }
        EmployeeEntity employe = employes.findById(employeId)
                .orElseThrow(() -> new ExpenseNotFoundException("Employé " + employeId + " introuvable."));
        employe.setRhId(rhId);
        employes.save(employe);
    }

    private static Role role(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessException("Choisissez un rôle.");
        }
        try {
            return Role.valueOf(code);
        } catch (IllegalArgumentException inconnu) {
            throw new BusinessException("Rôle inconnu : " + code + ".");
        }
    }

    private static void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            throw new BusinessException("Le mot de passe doit contenir au moins "
                    + LONGUEUR_MIN_MOT_DE_PASSE + " caractères.");
        }
    }
}
