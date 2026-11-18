package fr.alderanconseil.notafrais.model;

/**
 * Résultat de l'enregistrement d'une note de frais.
 *
 * @param id          identifiant de la note créée
 * @param indemniteKm détail du calcul au barème kilométrique, ou {@code null}
 *                    si la note n'est pas un déplacement en voiture personnelle
 */
public record SavedExpense(long id, MileageAllowance indemniteKm) {
}
