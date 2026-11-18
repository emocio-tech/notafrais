package fr.alderanconseil.notafrais.services;

import fr.alderanconseil.notafrais.erreurs.BaremeInconnu;
import fr.alderanconseil.notafrais.erreurs.ErreurMetier;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Calcul des indemnités kilométriques d'un déplacement en véhicule personnel.
 * <p>
 * Taux par kilomètre du barème fiscal des voitures, tranche « jusqu'à 5 000 km » :
 * l'indemnité d'un déplacement vaut distance × taux de la puissance fiscale.
 * Les véhicules de 7 CV et plus partagent le même taux.
 */
@Service
public class ServiceIndemnitesKm {

    static final Map<Integer, Double> BAREME_PAR_CV = Map.of(
            3, 0.529,
            4, 0.606,
            5, 0.636,
            6, 0.665,
            7, 0.697);

    static final int PUISSANCE_PLAFOND = 7;

    /**
     * Récupère le taux par kilomètre applicable à une puissance fiscale.
     *
     * @throws BaremeInconnu si aucun barème ne couvre cette puissance (moins de 3 CV)
     */
    public double recupererTauxParKm(int puissanceFiscale) {
        Double taux = BAREME_PAR_CV.get(Math.min(puissanceFiscale, PUISSANCE_PLAFOND));
        if (taux == null) {
            throw new BaremeInconnu("Aucun barème kilométrique pour une puissance de "
                    + puissanceFiscale + " CV.");
        }
        return taux;
    }

    /**
     * Calcule l'indemnité (arrondie au centime) d'un déplacement.
     *
     * @throws ErreurMetier si la distance est négative ou nulle
     * @throws BaremeInconnu si aucun barème ne couvre cette puissance
     */
    public double calculerIndemnite(int puissanceFiscale, double distanceKm) {
        if (!(distanceKm > 0)) {
            throw new ErreurMetier("La distance doit être strictement positive.");
        }
        double indemnite = distanceKm * recupererTauxParKm(puissanceFiscale);
        return Math.round(indemnite * 100) / 100.0;
    }
}
