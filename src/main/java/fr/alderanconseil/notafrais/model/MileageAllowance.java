package fr.alderanconseil.notafrais.model;

/**
 * Résultat du calcul de l'indemnité kilométrique d'un déplacement.
 *
 * @param puissanceFiscale puissance fiscale demandée (CV)
 * @param puissanceRetenue puissance fiscale réellement utilisée pour le barème (CV)
 * @param ajustement       explication de l'ajustement de puissance, ou {@code null} si aucun
 * @param distanceKm       distance du déplacement en km
 * @param tauxKm           taux du barème en euros par km
 * @param indemnite        indemnité en euros, arrondie au centime
 */
public record MileageAllowance(int puissanceFiscale, int puissanceRetenue, String ajustement,
                          double distanceKm, double tauxKm, double indemnite) {
}
