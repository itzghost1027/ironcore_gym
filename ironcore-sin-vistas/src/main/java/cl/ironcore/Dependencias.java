package cl.ironcore;

import cl.ironcore.dao.ClaseDAOImpl;
import cl.ironcore.dao.PagoDAOImpl;
import cl.ironcore.dao.PlanDAOImpl;
import cl.ironcore.dao.SocioDAOImpl;
import cl.ironcore.repository.ClaseRepository;
import cl.ironcore.repository.PagoRepository;
import cl.ironcore.repository.SocioRepository;

/**
 * Único lugar donde se eligen las implementaciones concretas de los DAO y se inyectan
 * en los Repository. Así los Repository solo conocen las INTERFACES DAO, y los controladores
 * solo conocen los Repository. Para cambiar de motor de persistencia se cambia solo esta clase.
 */
public final class Dependencias {

    private static final SocioRepository SOCIOS = new SocioRepository(new SocioDAOImpl(), new PlanDAOImpl());
    private static final ClaseRepository CLASES = new ClaseRepository(new ClaseDAOImpl());
    private static final PagoRepository PAGOS = new PagoRepository(new PagoDAOImpl());

    private Dependencias() { }

    public static SocioRepository socios() { return SOCIOS; }
    public static ClaseRepository clases() { return CLASES; }
    public static PagoRepository pagos() { return PAGOS; }
}
