package cl.ironcore.repository;

import cl.ironcore.dao.PagoDAO;
import cl.ironcore.excepciones.AccesoDatosException;
import cl.ironcore.modelo.Pago;
import cl.ironcore.modelo.Socio;

import java.sql.SQLException;
import java.util.List;

public class PagoRepository {

    private final PagoDAO pagoDAO;

    public PagoRepository(PagoDAO pagoDAO) {
        this.pagoDAO = pagoDAO;
    }

    public void registrar(Pago pago) throws AccesoDatosException {
        try {
            pagoDAO.insertar(pago);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar el pago.", e);
        }
    }

    public List<Pago> historial(Socio socio) throws AccesoDatosException {
        try {
            return pagoDAO.listarPorSocio(socio);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo cargar el historial de pagos.", e);
        }
    }
}
