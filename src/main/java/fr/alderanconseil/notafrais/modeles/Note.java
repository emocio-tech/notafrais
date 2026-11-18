package fr.alderanconseil.notafrais.modeles;

/**
 * Note de frais telle que restituée par la couche d'accès aux données :
 * l'employé y figure déjà sous son nom complet.
 *
 * @param distanceKm distance d'un déplacement en voiture personnelle, ou {@code null}
 *                   si la note n'est pas une indemnité kilométrique
 */
public record Note(long id, long employeId, String employe, String date, String categorie,
                   String libelle, double montantHt, String statut, Double distanceKm) {

    /**
     * Indique si la note est une indemnité kilométrique (déplacement en voiture personnelle).
     */
    public boolean estIndemniteKm() {
        return distanceKm != null;
    }
}
