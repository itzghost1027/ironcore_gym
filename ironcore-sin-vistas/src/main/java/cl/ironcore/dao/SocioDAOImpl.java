package cl.ironcore.dao;

import cl.ironcore.modelo.Plan;
import cl.ironcore.modelo.PlanFactory;
import cl.ironcore.modelo.Socio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC. Todas las consultas usan PreparedStatement con
 * parámetros "?" (nunca se concatenan valores al SQL: evita inyección SQL).
 * Las escrituras verifican cuántas filas afectaron.
 */
public class SocioDAOImpl implements SocioDAO {

    private static final String SELECT_BASE =
            "SELECT s.rut, s.nombre, s.apellido, s.correo, s.telefono, s.fecha_inscripcion, "
          + "       p.id_plan, p.nombre AS nombre_plan, p.tipo, p.precio_base "
          + "FROM socio s JOIN plan p ON s.id_plan = p.id_plan ";

    private static final String SQL_LISTAR = SELECT_BASE + "ORDER BY s.apellido, s.nombre";
    private static final String SQL_BUSCAR = SELECT_BASE + "WHERE s.rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO socio (rut, nombre, apellido, correo, telefono, fecha_inscripcion, id_plan) "
          + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE socio SET nombre = ?, apellido = ?, correo = ?, telefono = ?, "
          + "fecha_inscripcion = ?, id_plan = ? WHERE rut = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM socio WHERE rut = ?";

    @Override
    public List<Socio> listar() throws SQLException {
        List<Socio> socios = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                socios.add(mapear(rs));
            }
        }
        return socios;
    }

    @Override
    public Socio buscarPorRut(String rut) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public void insertar(Socio s) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, s.getRut());
            ps.setString(2, s.getNombre());
            ps.setString(3, s.getApellido());
            ps.setString(4, s.getCorreo());
            ps.setString(5, s.getTelefono());
            ps.setDate(6, Date.valueOf(s.getFechaInscripcion()));
            ps.setInt(7, s.getPlan().getId());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se insertó el socio " + s.getRut() + ".");
            }
        }
    }

    @Override
    public void actualizar(Socio s) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getApellido());
            ps.setString(3, s.getCorreo());
            ps.setString(4, s.getTelefono());
            ps.setDate(5, Date.valueOf(s.getFechaInscripcion()));
            ps.setInt(6, s.getPlan().getId());
            ps.setString(7, s.getRut());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe un socio con RUT " + s.getRut() + ".");
            }
        }
    }

    @Override
    public void eliminar(String rut) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, rut);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe un socio con RUT " + rut + ".");
            }
        }
    }

    /**
     * Convierte la fila actual del ResultSet en un Socio con su Plan correcto.
     * Es estático y de paquete para que ClaseDAOImpl y PagoDAOImpl lo reutilicen.
     */
    static Socio mapear(ResultSet rs) throws SQLException {
        Plan plan = PlanFactory.crear(
                rs.getString("tipo"),
                rs.getInt("id_plan"),
                rs.getString("nombre_plan"),
                rs.getDouble("precio_base"));
        return new Socio(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("correo"),
                rs.getString("telefono"),
                rs.getDate("fecha_inscripcion").toLocalDate(),
                plan);
    }
}
