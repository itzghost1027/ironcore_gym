package cl.ironcore.modelo;

/** Se paga por 3 meses con 10% de descuento. */
public class PlanTrimestral extends Plan {

    private static final double DESCUENTO = 0.10;

    public PlanTrimestral(int id, String nombre, double precioBase) {
        super(id, nombre, precioBase);
    }

    @Override
    public double calcularCuota() {
        return getPrecioBase() * 3 * (1 - DESCUENTO);
    }

    @Override
    public String getTipo() {
        return "TRIMESTRAL";
    }
}
