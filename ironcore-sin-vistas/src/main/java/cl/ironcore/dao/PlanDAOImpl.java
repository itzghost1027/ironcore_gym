package cl.ironcore.dao;

import cl.ironcore.modelo.Plan;
import cl.ironcore.modelo.PlanFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlanDAOImpl implements PlanDAO {

    private static final String SQL_LISTAR =
            "SELECT id_plan, nombre, tipo, precio_base FROM plan ORDER BY id_plan";

    @Override
    public List<Plan> listar() throws SQLException {
        List<Plan> planes = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                planes.add(PlanFactory.crear(
                        rs.getString("tipo"),
                        rs.getInt("id_plan"),
                        rs.getString("nombre"),
                        rs.getDouble("precio_base")));
            }
        }
        return planes;
    }
}
