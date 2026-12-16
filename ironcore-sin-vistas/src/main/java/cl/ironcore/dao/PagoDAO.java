package cl.ironcore.dao;

import cl.ironcore.modelo.Pago;
import cl.ironcore.modelo.Socio;

import java.sql.SQLException;
import java.util.List;

public interface PagoDAO {
    /** Guarda el pago y le asigna el id generado por la base de datos. */
    void insertar(Pago pago) throws SQLException;

    /** Historial de pagos del socio, del más reciente al más antiguo. */
    List<Pago> listarPorSocio(Socio socio) throws SQLException;
}
