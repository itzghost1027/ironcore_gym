package cl.ironcore.excepciones;

/** Se lanza cuando se intenta registrar un socio con un RUT que ya existe. */
public class SocioDuplicadoException extends Exception {
    public SocioDuplicadoException(String rut) {
        super("Ya existe un socio registrado con el RUT " + rut + ".");
    }
}
