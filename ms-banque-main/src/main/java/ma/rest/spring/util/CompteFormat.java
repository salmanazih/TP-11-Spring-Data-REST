package ma.rest.spring.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class CompteFormat {

    private CompteFormat() {
    }

    public static String montant(double valeur) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.FRANCE);
        return format.format(valeur);
    }
}
