package cl.ironcore.modelo;

/**
 * Contrato para todo lo que tenga un monto asociado:
 * un Plan se "paga" (cuota del socio) y un Entrenador "cobra" (sueldo).
 * Clases sin relación de herencia comparten comportamiento gracias a la interfaz.
 */
public interface Pagable {
    double calcularMonto();
}
