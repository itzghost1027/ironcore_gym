package cl.ironcore.modelo;

import java.util.Objects;

/**
 * Clase abstracta base de Socio y Entrenador.
 * No se puede instanciar: obliga a las subclases a definir su rol.
 */
public abstract class Persona {

    private String rut;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;

    protected Persona(String rut, String nombre, String apellido, String correo, String telefono) {
        this.rut = rut;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
    }

    /** Cada subclase declara qué rol cumple dentro del gimnasio. */
    public abstract String getRol();

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /** Dos personas son la misma si son del mismo tipo y tienen el mismo RUT (permite usar Set). */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) return true;
        if (otro == null || getClass() != otro.getClass()) return false;
        return Objects.equals(rut, ((Persona) otro).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), rut);
    }

    @Override
    public String toString() {
        return getRol() + ": " + getNombreCompleto() + " (" + rut + ")";
    }
}
