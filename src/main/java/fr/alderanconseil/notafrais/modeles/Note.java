package fr.alderanconseil.notafrais.modeles;

/**
 * Note de frais telle que restituée par la couche d'accès aux données :
 * l'employé y figure déjà sous son nom complet.
 */
public record Note(long id, long employeId, String employe, String date, String categorie,
                   String libelle, double montantHt, String statut) {
}
