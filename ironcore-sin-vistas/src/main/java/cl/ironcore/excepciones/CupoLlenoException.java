package cl.ironcore.excepciones;

/** Se lanza cuando se intenta inscribir a un socio en una clase sin cupos. */
public class CupoLlenoException extends Exception {
    public CupoLlenoException(String mensaje) {
        super(mensaje);
    }
}
