package cl.ironcore.dao;

import cl.ironcore.modelo.Clase;
import cl.ironcore.modelo.Entrenador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClaseDAOImpl implements ClaseDAO {

    private static final String SQL_CLASES =
            "SELECT c.id_clase, c.nombre, c.horario, c.cupo_max, "
          + "       e.rut AS ent_rut, e.nombre AS ent_nombre, e.apellido AS ent_apellido, "
          + "       e.correo AS ent_correo, e.telefono AS ent_telefono, "
          + "       e.especialidad AS ent_especialidad, e.sueldo_base AS ent_sueldo "
          + "FROM clase c JOIN entrenador e ON e.rut = c.rut_entrenador ";

    private static final String SQL_INSCRITOS =
            "SELECT i.id_clase, s.rut, s.nombre, s.apellido, s.correo, s.telefono, s.fecha_inscripcion, "
          + "       p.id_plan, p.nombre AS nombre_plan, p.tipo, p.precio_base "
          + "FROM inscripcion_clase i "
          + "JOIN socio s ON s.rut = i.rut_socio "
          + "JOIN plan p ON p.id_plan = s.id_plan ";

    private static final String SQL_CLASES_TODAS = SQL_CLASES + "ORDER BY c.id_clase";
    private static final String SQL_CLASES_POR_ID = SQL_CLASES + "WHERE c.id_clase = ? ORDER BY c.id_clase";
    private static final String SQL_INSCRITOS_TODOS = SQL_INSCRITOS + "ORDER BY s.apellido, s.nombre";
    private static final String SQL_INSCRITOS_POR_CLASE =
            SQL_INSCRITOS + "WHERE i.id_clase = ? ORDER BY s.apellido, s.nombre";

    private static final String SQL_INSERTAR_INSCRIPCION =
            "INSERT INTO inscripcion_clase (rut_socio, id_clase) VALUES (?, ?)";
    private static final String SQL_ELIMINAR_INSCRIPCION =
            "DELETE FROM inscripcion_clase WHERE rut_socio = ? AND id_clase = ?";

    @Override
    public List<Clase> listar() throws SQLException {
        return cargar(null);
    }

    @Override
    public Clase buscarPorId(int idClase) throws SQLException {
        List<Clase> encontradas = cargar(idClase);
        return encontradas.isEmpty() ? null : encontradas.get(0);
    }

    @Override
    public void insertarInscripcion(String rutSocio, int idClase) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_INSCRIPCION)) {
            ps.setString(1, rutSocio);
            ps.setInt(2, idClase);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se registró la inscripción.");
            }
        }
    }

    @Override
    public void eliminarInscripcion(String rutSocio, int idClase) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR_INSCRIPCION)) {
            ps.setString(1, rutSocio);
            ps.setInt(2, idClase);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("El socio no estaba inscrito en esa clase.");
            }
        }
    }

    /**
     * Carga las clases (todas, o solo la indicada) y luego sus inscritos con una segunda consulta.
     * Cada consulta es una constante completa (sin armar texto en ejecución); los valores van con "?".
     */
    private List<Clase> cargar(Integer idClase) throws SQLException {
        Map<Integer, Clase> porId = new LinkedHashMap<>();

        try (Connection con = ConexionBD.getConexion()) {
            String sqlClases = idClase == null ? SQL_CLASES_TODAS : SQL_CLASES_POR_ID;
            try (PreparedStatement ps = con.prepareStatement(sqlClases)) {
                if (idClase != null) {
                    ps.setInt(1, idClase);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Entrenador entrenador = new Entrenador(
                                rs.getString("ent_rut"), rs.getString("ent_nombre"),
                                rs.getString("ent_apellido"), rs.getString("ent_correo"),
                                rs.getString("ent_telefono"), rs.getString("ent_especialidad"),
                                rs.getDouble("ent_sueldo"));
                        Clase clase = new Clase(rs.getInt("id_clase"), rs.getString("nombre"),
                                rs.getString("horario"), rs.getInt("cupo_max"), entrenador);
                        porId.put(clase.getId(), clase);
                    }
                }
            }

            String sqlInscritos = idClase == null ? SQL_INSCRITOS_TODOS : SQL_INSCRITOS_POR_CLASE;
            try (PreparedStatement ps = con.prepareStatement(sqlInscritos)) {
                if (idClase != null) {
                    ps.setInt(1, idClase);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Clase clase = porId.get(rs.getInt("id_clase"));
                        if (clase != null) {
                            clase.cargarInscrito(SocioDAOImpl.mapear(rs));
                        }
                    }
                }
            }
        }
        return new ArrayList<>(porId.values());
    }
}
