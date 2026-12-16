package cl.ironcore.modelo;

import cl.ironcore.util.Formato;

/**
 * Clase abstracta: define QUÉ es un plan, pero deja a cada subclase decidir
 * CÓMO se calcula su monto. Aquí está el polimorfismo del proyecto:
 * el mismo mensaje calcularCuota() produce resultados distintos según el objeto.
 */
public abstract class Plan implements Pagable {

    private int id;
    private String nombre;
    private double precioBase;

    protected Plan(int id, String nombre, double precioBase) {
        this.id = id;
        this.nombre = nombre;
        this.precioBase = precioBase;
    }

    /** Monto total que paga el socio por este plan, según su duración y descuento. */
    public abstract double calcularCuota();

    /**
     * SOBRECARGA: mismo nombre que calcularCuota(), distinta lista de parámetros.
     * Aplica un descuento promocional (en porcentaje) sobre la cuota normal del plan.
     */
    public double calcularCuota(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100.");
        }
        return calcularCuota() * (100 - porcentajeDescuento) / 100.0;
    }

    /** Identificador del tipo, coincide con la columna plan.tipo de la BD. */
    public abstract String getTipo();

    @Override
    public double calcularMonto() {
        return calcularCuota();
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecioBase() { return precioBase; }

    /** Texto que se ve en el ComboBox del formulario. */
    @Override
    public String toString() {
        return nombre + " (" + Formato.moneda(calcularCuota()) + ")";
    }
}
