package cl.ironcore.repository;

import cl.ironcore.dao.ClaseDAO;
import cl.ironcore.excepciones.AccesoDatosException;
import cl.ironcore.excepciones.CupoLlenoException;
import cl.ironcore.excepciones.InscripcionDuplicadaException;
import cl.ironcore.modelo.Clase;
import cl.ironcore.modelo.Socio;

import java.sql.SQLException;
import java.util.List;

/** Reglas de negocio de clases e inscripciones. El controlador solo habla con esta clase. */
public class ClaseRepository {

    private final ClaseDAO claseDAO;

    public ClaseRepository(ClaseDAO claseDAO) {
        this.claseDAO = claseDAO;
    }

    public List<Clase> listarClases() throws AccesoDatosException {
        try {
            return claseDAO.listar();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron cargar las clases.", e);
        }
    }

    /**
     * Vuelve a leer la clase desde la BD (para no decidir con datos viejos), valida con la
     * regla del modelo (cupo y duplicado) y solo entonces guarda la inscripción.
     */
    public void inscribir(Clase clase, Socio socio)
            throws CupoLlenoException, InscripcionDuplicadaException, AccesoDatosException {
        try {
            Clase actual = claseDAO.buscarPorId(clase.getId());
            if (actual == null) {
                throw new AccesoDatosException("La clase ya no existe.", null);
            }
            actual.inscribir(socio);                                  // puede lanzar las excepciones de negocio
            claseDAO.insertarInscripcion(socio.getRut(), clase.getId());
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar la inscripción.", e);
        }
    }

    public void retirar(Clase clase, Socio socio) throws AccesoDatosException {
        try {
            claseDAO.eliminarInscripcion(socio.getRut(), clase.getId());
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo retirar al socio de la clase.", e);
        }
    }
}
