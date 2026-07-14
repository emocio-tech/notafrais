package fr.alderanconseil.notafrais.services;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;

/**
 * Calculs de TVA et de montants TTC pour les notes de frais.
 */
public class ServiceTva {

    static final Map<String, Double> TAUX_TVA = Map.of(
            "restaurant", 0.10,
            "transport", 0.10,
            "hebergement", 0.10,
            "divers", 0.20);

    static final double TAUX_DEFAUT = 0.20;

    /**
     * Récupère le taux de TVA applicable à une catégorie de note de frais.
     */
    public static double recupererTauxTva(String categorie) {
        String cle = Normalizer.normalize(categorie, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        return TAUX_TVA.getOrDefault(cle, TAUX_DEFAUT);
    }

    /**
     * Calcule le montant TTC (arrondi au centime) à partir du montant HT et de la catégorie.
     */
    public static double calculerTtc(double montantHt, String categorie) {
        double ttc = montantHt * (1 + recupererTauxTva(categorie));
        return Math.round(ttc * 100) / 100.0;
    }
}
