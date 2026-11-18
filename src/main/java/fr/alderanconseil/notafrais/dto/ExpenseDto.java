package fr.alderanconseil.notafrais.dto;

/**
 * Note de frais renvoyée par l'API et affichée par les pages (liste, détail).
 *
 * @param employe    nom complet de l'employé
 * @param date       date au format {@code yyyy-MM-dd}
 * @param tva        montant de TVA, nul pour une indemnité kilométrique
 * @param distanceKm distance d'un déplacement en voiture personnelle, ou {@code null}
 * @param statut     nom d'une valeur de {@link fr.alderanconseil.notafrais.model.ExpenseStatus}
 */
public record ExpenseDto(long id, long employeId, String employe, String date, String categorie,
                         String libelle, double montantHt, double tva, double montantTtc,
                         Double distanceKm, String statut) {
}
