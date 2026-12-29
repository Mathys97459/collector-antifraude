package shop.collector.antifraude.analyse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import org.springframework.stereotype.Component;

/** Règles de détection d'un changement de prix anormal (US11). */
@Component
public class DetecteurPrix {

    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    private final SeuilsProperties seuils;

    public DetecteurPrix(SeuilsProperties seuils) {
        this.seuils = seuils;
    }

    /** Variation en pourcentage, positive pour une hausse. */
    public static BigDecimal variation(BigDecimal ancien, BigDecimal nouveau) {
        return nouveau.subtract(ancien).multiply(CENT).divide(ancien, 2, RoundingMode.HALF_UP);
    }

    /**
     * @param changementsDansLHeure changements de prix du même article dans l'heure précédente, celui-ci compris
     * @return le motif de suspicion, vide si le changement paraît normal
     */
    public Optional<String> motif(BigDecimal ancien, BigDecimal nouveau, long changementsDansLHeure) {
        BigDecimal variation = variation(ancien, nouveau);
        if (variation.doubleValue() > seuils.hausseMaxPourcent()) {
            return Optional.of("Hausse de " + variation + " % (seuil " + seuils.hausseMaxPourcent() + " %)");
        }
        if (-variation.doubleValue() > seuils.baisseMaxPourcent()) {
            return Optional.of("Baisse de " + variation.negate() + " % (seuil " + seuils.baisseMaxPourcent() + " %)");
        }
        if (changementsDansLHeure > seuils.changementsMaxParHeure()) {
            return Optional.of(changementsDansLHeure + " changements de prix en une heure (seuil "
                + seuils.changementsMaxParHeure() + ")");
        }
        return Optional.empty();
    }
}
