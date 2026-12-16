package cl.ironcore.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Utilidades de presentación. */
public final class Formato {

    private static final NumberFormat PESOS =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    private Formato() { }

    public static String moneda(double monto) {
        return PESOS.format(monto);
    }
}
