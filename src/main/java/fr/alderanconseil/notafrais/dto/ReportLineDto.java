package fr.alderanconseil.notafrais.dto;

/**
 * Ligne du rapport mensuel : total TTC des notes validées d'un employé.
 *
 * @param employe  nom complet de l'employé
 * @param totalTtc total TTC en euros, arrondi au centime
 */
public record ReportLineDto(String employe, double totalTtc) {
}
