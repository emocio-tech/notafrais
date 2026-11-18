package fr.alderanconseil.notafrais.model;

/**
 * Rôles des comptes, du moins au plus étendu. La hiérarchie est cumulative :
 * {@code ROLE_ADMIN > ROLE_RH > ROLE_EMPLOYEE > ROLE_USER} (voir {@code SecurityConfig}).
 */
public enum Role {

    /** Compte de base, sans accès aux notes de frais. */
    ROLE_USER("Compte sans accès"),
    /** Saisit ses propres notes, validées par son RH. */
    ROLE_EMPLOYEE("Employé"),
    /** Valide ou refuse les notes des employés qui lui sont rattachés. */
    ROLE_RH("RH"),
    /** Toutes les permissions, dont la gestion des comptes. */
    ROLE_ADMIN("Administrateur");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /**
     * Indique si ce rôle inclut le rôle donné dans la hiérarchie.
     */
    public boolean inclut(Role autre) {
        return ordinal() >= autre.ordinal();
    }
}
