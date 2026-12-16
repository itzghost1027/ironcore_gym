package cl.ironcore.excepciones;

/**
 * Envuelve los errores técnicos de la base de datos (SQLException) para que
 * las capas superiores (controlador/vista) no dependan de JDBC.
 */
public class AccesoDatosException extends Exception {
    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
