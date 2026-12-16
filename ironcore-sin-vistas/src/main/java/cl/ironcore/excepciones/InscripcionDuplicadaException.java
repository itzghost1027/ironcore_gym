package cl.ironcore.excepciones;

/** Se lanza cuando un socio ya está inscrito en la clase. */
public class InscripcionDuplicadaException extends Exception {
    public InscripcionDuplicadaException(String mensaje) {
        super(mensaje);
    }
}
