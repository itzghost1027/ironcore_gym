package cl.ironcore.modelo;

/** Profesional que dicta clases. Implementa Pagable: su monto es el sueldo base. */
public class Entrenador extends Persona implements Pagable {

    private String especialidad;
    private double sueldoBase;

    public Entrenador(String rut, String nombre, String apellido, String correo, String telefono,
                      String especialidad, double sueldoBase) {
        super(rut, nombre, apellido, correo, telefono);
        this.especialidad = especialidad;
        this.sueldoBase = sueldoBase;
    }

    @Override
    public String getRol() {
        return "Entrenador";
    }

    @Override
    public double calcularMonto() {
        return sueldoBase;
    }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public double getSueldoBase() { return sueldoBase; }
    public void setSueldoBase(double sueldoBase) { this.sueldoBase = sueldoBase; }
}
