package cl.ironcore.modelo;

import java.time.LocalDate;

/** Cliente del gimnasio. Tiene exactamente un Plan contratado. */
public class Socio extends Persona {

    private LocalDate fechaInscripcion;
    private Plan plan;

    public Socio(String rut, String nombre, String apellido, String correo, String telefono,
                 LocalDate fechaInscripcion, Plan plan) {
        super(rut, nombre, apellido, correo, telefono);
        this.fechaInscripcion = fechaInscripcion;
        this.plan = plan;
    }

    @Override
    public String getRol() {
        return "Socio";
    }

    public LocalDate getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(LocalDate fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }

    public Plan getPlan() { return plan; }
    public void setPlan(Plan plan) { this.plan = plan; }
}
