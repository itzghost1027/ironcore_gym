package cl.ironcore.modelo;

import cl.ironcore.excepciones.CupoLlenoException;
import cl.ironcore.excepciones.InscripcionDuplicadaException;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

/** Clase grupal dictada por un entrenador, con cupo limitado. */
public class Clase {

    private final int id;
    private final String nombre;
    private final String horario;
    private final int cupoMax;
    private final Entrenador entrenador;

    // Set: un socio no puede estar dos veces en la misma clase. LinkedHashSet conserva el orden de llegada.
    private final Set<Socio> inscritos = new LinkedHashSet<>();

    public Clase(int id, String nombre, String horario, int cupoMax, Entrenador entrenador) {
        this.id = id;
        this.nombre = nombre;
        this.horario = horario;
        this.cupoMax = cupoMax;
        this.entrenador = entrenador;
    }

    /** Regla de negocio: no se repite el socio y no se supera el cupo. */
    public void inscribir(Socio socio) throws CupoLlenoException, InscripcionDuplicadaException {
        if (inscritos.contains(socio)) {
            throw new InscripcionDuplicadaException(
                    socio.getNombreCompleto() + " ya está inscrito en \"" + nombre + "\".");
        }
        if (inscritos.size() >= cupoMax) {
            throw new CupoLlenoException("La clase \"" + nombre + "\" no tiene cupos disponibles.");
        }
        inscritos.add(socio);
    }

    /** Retira a un socio por RUT recorriendo el conjunto con un Iterator. Devuelve true si estaba inscrito. */
    public boolean retirar(String rut) {
        Iterator<Socio> it = inscritos.iterator();
        while (it.hasNext()) {
            if (it.next().getRut().equals(rut)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    /** Usado por el DAO para reconstruir la clase con lo que ya está guardado (sin revalidar). */
    public void cargarInscrito(Socio socio) {
        inscritos.add(socio);
    }

    public int getCuposDisponibles() {
        return cupoMax - inscritos.size();
    }

    public Set<Socio> getInscritos() { return Collections.unmodifiableSet(inscritos); }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getHorario() { return horario; }
    public int getCupoMax() { return cupoMax; }
    public Entrenador getEntrenador() { return entrenador; }
}
