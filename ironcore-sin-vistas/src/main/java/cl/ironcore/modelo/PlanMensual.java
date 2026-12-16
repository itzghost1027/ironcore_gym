package cl.ironcore.modelo;

/** Se paga mes a mes, sin descuento. */
public class PlanMensual extends Plan {

    public PlanMensual(int id, String nombre, double precioBase) {
        super(id, nombre, precioBase);
    }

    @Override
    public double calcularCuota() {
        return getPrecioBase();
    }

    @Override
    public String getTipo() {
        return "MENSUAL";
    }
}
