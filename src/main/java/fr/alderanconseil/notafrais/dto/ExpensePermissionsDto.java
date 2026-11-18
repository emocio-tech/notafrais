package fr.alderanconseil.notafrais.dto;

/**
 * Droits de l'utilisateur connecté sur une note, pour la page de détail.
 *
 * @param peutDecider {@code true} si l'utilisateur peut valider, refuser ou remettre en attente la note
 * @param validateur  nom du RH qui valide les notes de l'auteur, ou {@code null} s'il n'en a pas
 * @param message     explication affichée à la place des boutons de décision, ou {@code null}
 */
public record ExpensePermissionsDto(boolean peutDecider, String validateur, String message) {
}
