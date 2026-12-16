package cl.ironcore.dao;

import cl.ironcore.modelo.Plan;

import java.sql.SQLException;
import java.util.List;

public interface PlanDAO {
    List<Plan> listar() throws SQLException;
}
