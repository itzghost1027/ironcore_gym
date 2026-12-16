package cl.ironcore.repository;

import cl.ironcore.dao.PlanDAO;
import cl.ironcore.dao.SocioDAO;
import cl.ironcore.excepciones.AccesoDatosException;
import cl.ironcore.excepciones.SocioDuplicadoException;
import cl.ironcore.modelo.Plan;
import cl.ironcore.modelo.Socio;

import java.sql.SQLException;
import java.util.List;

/**
 * Capa que usa el controlador. Aplica reglas de negocio (ej. RUT único)
 * y traduce SQLException a AccesoDatosException, de modo que el
 * controlador NUNCA toca JDBC ni sabe cómo se guardan los datos.
 */
public class SocioRepository {

    private final SocioDAO socioDAO;
    private final PlanDAO planDAO;

    /** Recibe los DAO por su INTERFAZ; quién los crea se decide en cl.ironcore.Dependencias. */
    public SocioRepository(SocioDAO socioDAO, PlanDAO planDAO) {
        this.socioDAO = socioDAO;
        this.planDAO = planDAO;
    }

    public List<Socio> listarSocios() throws AccesoDatosException {
        try {
            return socioDAO.listar();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron cargar los socios.", e);
        }
    }

    public List<Plan> listarPlanes() throws AccesoDatosException {
        try {
            return planDAO.listar();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron cargar los planes.", e);
        }
    }

    public void guardar(Socio socio) throws SocioDuplicadoException, AccesoDatosException {
        try {
            if (socioDAO.buscarPorRut(socio.getRut()) != null) {
                throw new SocioDuplicadoException(socio.getRut());
            }
            socioDAO.insertar(socio);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el socio.", e);
        }
    }

    public void actualizar(Socio socio) throws AccesoDatosException {
        try {
            socioDAO.actualizar(socio);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el socio.", e);
        }
    }

    public void eliminar(String rut) throws AccesoDatosException {
        try {
            socioDAO.eliminar(rut);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar el socio.", e);
        }
    }
}
