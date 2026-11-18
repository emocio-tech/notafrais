package fr.alderanconseil.notafrais.dto;

/**
 * Saisie d'une nouvelle note de frais, en JSON ({@code POST /notes}) ou depuis le formulaire HTML.
 *
 * @param date       date au format {@code yyyy-MM-dd}
 * @param montantHt  montant HT, ignoré si une distance est fournie
 * @param distanceKm distance d'un déplacement en voiture personnelle, ou {@code null}
 */
public record ExpenseRequestDto(Long employeId, String date, String categorie, String libelle,
                                Double montantHt, Double distanceKm) {
}
