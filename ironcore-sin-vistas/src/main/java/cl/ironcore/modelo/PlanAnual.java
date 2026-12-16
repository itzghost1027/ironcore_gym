package cl.ironcore.modelo;

/** Se paga por 12 meses con 20% de descuento. */
public class PlanAnual extends Plan {

    private static final double DESCUENTO = 0.20;

    public PlanAnual(int id, String nombre, double precioBase) {
        super(id, nombre, precioBase);
    }

    @Override
    public double calcularCuota() {
        return getPrecioBase() * 12 * (1 - DESCUENTO);
    }

    @Override
    public String getTipo() {
        return "ANUAL";
    }
}
