package fr.alderanconseil.notafrais.dto;

/**
 * Utilisateur connecté, tel qu'affiché par les pages (barre du haut, navigation selon le rôle).
 *
 * @param role          code du rôle ({@code ROLE_RH}...)
 * @param roleLibelle   libellé du rôle ({@code RH}, {@code Employé}...)
 * @param employeId     fiche employé liée, ou {@code null}
 * @param rhNom         nom du RH qui valide ses notes, ou {@code null}
 * @param notesAValider pour un RH, nombre de notes de son équipe en attente de décision
 */
public record CurrentUserDto(String nom, String email, String role, String roleLibelle, boolean admin, boolean rh,
                             boolean employe, Long employeId, String rhNom, long notesAValider) {
}
