package cl.ironcore.dao;

import cl.ironcore.modelo.Clase;

import java.sql.SQLException;
import java.util.List;

public interface ClaseDAO {
    /** Todas las clases, con su entrenador y sus socios inscritos. */
    List<Clase> listar() throws SQLException;

    /** Una clase con su entrenador y sus inscritos, o null si no existe. */
    Clase buscarPorId(int idClase) throws SQLException;

    void insertarInscripcion(String rutSocio, int idClase) throws SQLException;

    void eliminarInscripcion(String rutSocio, int idClase) throws SQLException;
}
