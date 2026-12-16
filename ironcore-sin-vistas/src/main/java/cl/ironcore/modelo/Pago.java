package cl.ironcore.modelo;

import java.time.LocalDate;

/** Registro de un pago realizado por un socio. */
public class Pago {

    private int id;
    private final double monto;
    private final LocalDate fecha;
    private final Socio socio;

    /** Pago ya almacenado (con id). */
    public Pago(int id, double monto, LocalDate fecha, Socio socio) {
        this.id = id;
        this.monto = monto;
        this.fecha = fecha;
        this.socio = socio;
    }

    /** Pago nuevo, aún sin id (el id lo genera la base de datos). */
    public Pago(double monto, LocalDate fecha, Socio socio) {
        this(0, monto, fecha, socio);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public double getMonto() { return monto; }
    public LocalDate getFecha() { return fecha; }
    public Socio getSocio() { return socio; }
}
