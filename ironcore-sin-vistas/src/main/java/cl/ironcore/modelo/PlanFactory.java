package cl.ironcore.modelo;

/**
 * Convierte el texto guardado en la BD (columna "tipo") en el objeto
 * Java correcto. Así el DAO no necesita conocer cada subclase de Plan.
 */
public final class PlanFactory {

    private PlanFactory() { }

    public static Plan crear(String tipo, int id, String nombre, double precioBase) {
        return switch (tipo) {
            case "MENSUAL"    -> new PlanMensual(id, nombre, precioBase);
            case "TRIMESTRAL" -> new PlanTrimestral(id, nombre, precioBase);
            case "ANUAL"      -> new PlanAnual(id, nombre, precioBase);
            default -> throw new IllegalArgumentException("Tipo de plan desconocido: " + tipo);
        };
    }
}
