package cl.ironcore.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Único lugar donde se configura la conexión. Si cambia la URL, el usuario
 * o la clave, se modifica solo aquí. Valores por defecto de XAMPP:
 * usuario "root" y clave vacía.
 */
public final class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/gimnasio_ironcore"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() { }

    /**
     * Cierre explícito de una conexión (no hace nada si es null). Los DAO usan try-with-resources,
     * que cierra solo; este método sirve cuando la conexión se maneja fuera de ese bloque.
     */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // ya estaba cerrada o se perdió: no hay nada más que liberar
            }
        }
    }

    /** Abre una conexión nueva. Quien la pide la cierra (try-with-resources). */
    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
