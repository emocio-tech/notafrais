package fr.alderanconseil.notafrais.service;

import fr.alderanconseil.notafrais.exception.UnknownMileageRateException;
import fr.alderanconseil.notafrais.dto.MileageAllowanceDto;
import fr.alderanconseil.notafrais.exception.BusinessException;
import fr.alderanconseil.notafrais.mapper.MileageAllowanceMapper;
import fr.alderanconseil.notafrais.model.MileageAllowance;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Calcul des indemnités kilométriques d'un déplacement.
 */
@Service
public class MileageAllowanceService {

    /** Plus petite puissance fiscale prise en compte par le calcul. */
    static final int PUISSANCE_MIN = 2;

    /** Plus grande puissance fiscale prise en compte (ligne « 7 CV et plus » du barème). */
    static final int PUISSANCE_MAX = 7;

    /**
     * Barème en euros par kilomètre, selon la puissance fiscale (CV) du véhicule.
     * Tranche « jusqu'à 5 000 km » du barème 2026 des voitures thermiques, hybrides
     * et à hydrogène (inchangé depuis 2023). 2 et 3 CV relèvent de la ligne « 3 CV et moins ».
     */
    static final Map<Integer, Double> BAREME_PAR_CV = Map.of(
            2, 0.529,
            3, 0.529,
            4, 0.606,
            5, 0.636,
            6, 0.665,
            7, 0.697);

    private final MileageAllowanceMapper mapper;

    public MileageAllowanceService(MileageAllowanceMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Simule l'indemnité d'un déplacement pour une puissance fiscale et une distance données
     * (API). Mêmes règles et mêmes erreurs que {@link #calculerIndemnite(int, double)}.
     */
    public MileageAllowanceDto simulerIndemnite(int puissanceFiscale, double distanceKm) {
        return mapper.toDto(calculerIndemnite(puissanceFiscale, distanceKm));
    }

    /**
     * Calcule l'indemnité d'un déplacement (taux du barème × distance), arrondie au centime.
     * Une puissance hors de [{@value #PUISSANCE_MIN}, {@value #PUISSANCE_MAX}] CV est ramenée
     * à la borne la plus proche, et le résultat l'indique dans {@link MileageAllowance#ajustement()}.
     *
     * @throws UnknownMileageRateException si la puissance fiscale est nulle ou négative
     * @throws BusinessException  si la distance est négative
     */
    public MileageAllowance calculerIndemnite(int puissanceFiscale, double distanceKm) {
        if (puissanceFiscale <= 0) {
            throw new UnknownMileageRateException("Aucun barème kilométrique pour une puissance fiscale de "
                    + puissanceFiscale + " CV : la puissance doit être strictement positive.");
        }
        if (distanceKm < 0) {
            throw new BusinessException("La distance ne peut pas être négative.");
        }
        int puissanceRetenue = Math.max(PUISSANCE_MIN, Math.min(PUISSANCE_MAX, puissanceFiscale));
        String ajustement = decrireAjustement(puissanceFiscale, puissanceRetenue);
        double taux = BAREME_PAR_CV.get(puissanceRetenue);
        double indemnite = Math.round(taux * distanceKm * 100) / 100.0;
        return new MileageAllowance(puissanceFiscale, puissanceRetenue, ajustement, distanceKm, taux, indemnite);
    }

    private static String decrireAjustement(int demandee, int retenue) {
        if (demandee > retenue) {
            return "Puissance fiscale de " + demandee + " CV supérieure au maximum du barème : ramenée à "
                    + retenue + " CV (" + demandee + " CV > " + retenue + " CV).";
        }
        if (demandee < retenue) {
            return "Puissance fiscale de " + demandee + " CV inférieure au minimum du barème : ramenée à "
                    + retenue + " CV (" + demandee + " CV < " + retenue + " CV).";
        }
        return null;
    }
}
