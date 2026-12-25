package ma.rest.spring.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Montants {

    private static final int ECHELLE = 2;

    private Montants() {
    }

    public static double arrondir(double valeur) {
        return BigDecimal.valueOf(valeur).setScale(ECHELLE, RoundingMode.HALF_UP).doubleValue();
    }
}
