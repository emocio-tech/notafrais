package fr.alderanconseil.notafrais.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Réponse à la création d'une note de frais.
 *
 * @param indemniteKm détail du calcul au barème kilométrique ; absent de la réponse
 *                    si la note n'est pas un déplacement en voiture personnelle
 */
public record SavedExpenseDto(long id,
                              @JsonInclude(JsonInclude.Include.NON_NULL) MileageAllowanceDto indemniteKm) {
}
