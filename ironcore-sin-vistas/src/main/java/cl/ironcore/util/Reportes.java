package cl.ironcore.util;

import cl.ironcore.modelo.Pagable;
import cl.ironcore.modelo.Socio;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Cálculos del reporte simple. Usan ciclos y condiciones sobre colecciones tipadas. */
public final class Reportes {

    private Reportes() { }

    /** Suma lo que pagarían los socios con su plan actual. Opera sobre la interfaz Pagable (polimorfismo). */
    public static double recaudacionProyectada(List<Socio> socios) {
        double total = 0;
        for (Socio socio : socios) {
            if (socio.getPlan() != null) {
                Pagable pagable = socio.getPlan();
                total += pagable.calcularMonto();
            }
        }
        return total;
    }

    /** Cuenta cuántos socios hay por tipo de plan: {ANUAL=1, MENSUAL=2, ...}. */
    public static Map<String, Integer> contarPorTipoPlan(List<Socio> socios) {
        Map<String, Integer> conteo = new TreeMap<>();
        for (Socio socio : socios) {
            String tipo = socio.getPlan().getTipo();
            if (conteo.containsKey(tipo)) {
                conteo.put(tipo, conteo.get(tipo) + 1);
            } else {
                conteo.put(tipo, 1);
            }
        }
        return conteo;
    }

    /** Índice para buscar un socio por su RUT sin recorrer la lista. */
    public static Map<String, Socio> indexarPorRut(Collection<Socio> socios) {
        Map<String, Socio> indice = new LinkedHashMap<>();
        for (Socio socio : socios) {
            indice.put(socio.getRut(), socio);
        }
        return indice;
    }
}
