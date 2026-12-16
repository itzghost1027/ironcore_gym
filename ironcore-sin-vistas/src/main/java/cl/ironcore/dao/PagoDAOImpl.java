package cl.ironcore.dao;

import cl.ironcore.modelo.Pago;
import cl.ironcore.modelo.Socio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PagoDAOImpl implements PagoDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO pago (monto, fecha, rut_socio) VALUES (?, ?, ?)";
    private static final String SQL_LISTAR_POR_SOCIO =
            "SELECT id_pago, monto, fecha FROM pago WHERE rut_socio = ? ORDER BY fecha DESC, id_pago DESC";

    @Override
    public void insertar(Pago pago) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDouble(1, pago.getMonto());
            ps.setDate(2, Date.valueOf(pago.getFecha()));
            ps.setString(3, pago.getSocio().getRut());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se registró el pago.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    pago.setId(claves.getInt(1));
                }
            }
        }
    }

    @Override
    public List<Pago> listarPorSocio(Socio socio) throws SQLException {
        List<Pago> pagos = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR_POR_SOCIO)) {
            ps.setString(1, socio.getRut());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pagos.add(new Pago(rs.getInt("id_pago"), rs.getDouble("monto"),
                            rs.getDate("fecha").toLocalDate(), socio));
                }
            }
        }
        return pagos;
    }
}
