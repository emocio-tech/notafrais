package fr.alderanconseil.notafrais.repository.projection;

import fr.alderanconseil.notafrais.model.Role;

/**
 * Projection Spring Data d'un compte pour l'administration : rôle, fiche employé liée
 * et RH de cette fiche.
 */
public interface AccountSummary {

    Long getId();

    String getEmail();

    Role getRole();

    /** Fiche employé liée, {@code null} si aucune. */
    Long getEmployeId();

    /** Nom complet de l'employé lié, {@code null} si aucun. */
    String getEmployeNom();

    /** RH de l'employé lié, {@code null} si aucun. */
    Long getRhId();

    /** Nom complet du RH de l'employé lié, {@code null} si aucun. */
    String getRhNom();
}
