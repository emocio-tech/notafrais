package fr.alderanconseil.notafrais.security;

import fr.alderanconseil.notafrais.model.Role;

/**
 * Utilisateur connecté, reconstruit à chaque requête depuis son compte en base
 * (le jeton JWT ne sert qu'à prouver son identité).
 *
 * @param employeId  fiche employé liée, {@code null} pour un compte sans fiche
 * @param nomComplet nom de l'employé lié, ou l'email à défaut
 */
public record CurrentUser(long compteId, String email, Role role, Long employeId, String nomComplet) {

    public boolean estAdmin() {
        return role == Role.ROLE_ADMIN;
    }

    /**
     * Indique si le rôle de l'utilisateur inclut le rôle donné (hiérarchie des rôles).
     */
    public boolean aAuMoins(Role autre) {
        return role.inclut(autre);
    }
}
