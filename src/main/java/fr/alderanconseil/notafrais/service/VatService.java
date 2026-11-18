package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.model.Expense;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;

/**
 * Calculs de TVA et de montants TTC pour les notes de frais.
 */
public class VatService {

    static final Map<String, Double> TAUX_TVA = Map.of(
            "restaurant", 0.10,
            "transport", 0.10,
            "hebergement", 0.10,
            "divers", 0.20);

    static final double TAUX_DEFAUT = 0.20;

    private static String normaliser(String categorie) {
        return Normalizer.normalize(categorie, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    /**
     * Indique si la catégorie fait partie des catégories de frais connues.
     */
    public static boolean estCategorieConnue(String categorie) {
        return categorie != null && TAUX_TVA.containsKey(normaliser(categorie));
    }

    /**
     * Récupère le taux de TVA applicable à une catégorie de note de frais.
     */
    public static double recupererTauxTva(String categorie) {
        return TAUX_TVA.getOrDefault(normaliser(categorie), TAUX_DEFAUT);
    }

    /**
     * Calcule le montant TTC (arrondi au centime) à partir du montant HT et de la catégorie.
     */
    public static double calculerTtc(double montantHt, String categorie) {
        double ttc = montantHt * (1 + recupererTauxTva(categorie));
        return Math.round(ttc * 100) / 100.0;
    }

    /**
     * Calcule le montant TTC d'une note. Une indemnité kilométrique n'est pas soumise
     * à la TVA : son montant TTC est égal à son montant HT.
     */
    public static double calculerTtc(Expense note) {
        if (note.estIndemniteKm()) {
            return note.montantHt();
        }
        return calculerTtc(note.montantHt(), note.categorie());
    }
}
