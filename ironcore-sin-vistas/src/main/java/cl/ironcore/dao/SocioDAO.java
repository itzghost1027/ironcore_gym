package cl.ironcore.dao;

import cl.ironcore.modelo.Socio;

import java.sql.SQLException;
import java.util.List;

/** Contrato de acceso a datos de Socio. Los detalles de JDBC quedan en la implementación. */
public interface SocioDAO {
    List<Socio> listar() throws SQLException;
    Socio buscarPorRut(String rut) throws SQLException;
    void insertar(Socio socio) throws SQLException;
    void actualizar(Socio socio) throws SQLException;
    void eliminar(String rut) throws SQLException;
}
