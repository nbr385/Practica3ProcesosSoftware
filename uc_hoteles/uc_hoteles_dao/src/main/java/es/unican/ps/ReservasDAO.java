package es.unican.ps;

import java.util.List;

import es.unican.ps.uc_hoteles.dao.IReservasDAO;
import es.unican.ps.uc_hoteles.dominio.DatosCliente;
import es.unican.ps.uc_hoteles.dominio.Reserva;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class ReservasDAO implements IReservasDAO {

    @PersistenceContext(unitName = "UCHoteles")
    private EntityManager em;

    /**
     * @see IReservasDAO#reserva(int)
     */
    @Override
    public Reserva reserva(int id) {
        return em.find(Reserva.class, id);
    }

    /**
     * @see IReservasDAO#reservas()
     */
    @Override
    public List<Reserva> reservas() {
        return em.createQuery("SELECT r FROM Reserva r", Reserva.class).getResultList();
    }

    /**
     * @see IReservasDAO#creaReserva(Reserva)
     */
    @Override
    public Reserva creaReserva(Reserva r) {
        if (r == null) {
            return null;
        }
        DatosCliente cliente = r.getCliente();
        if (cliente != null && cliente.getDni() != null) {
            DatosCliente existente = em.find(DatosCliente.class, cliente.getDni());
            if (existente != null) {
                // Si ya existe en BD, reutilizamos el cliente gestionado
                r.setCliente(existente);
            } else {
                // Si es nuevo, lo insertamos
                em.persist(cliente);
            }
        }
        em.persist(r);
        return r;
    }

    /**
     * @see IReservasDAO#eliminaReserva(Reserva)
     */
    @Override
    public boolean eliminaReserva(Reserva r) {
        if (r == null) {
            return false;
        }

        Reserva gestionada;
        if (em.contains(r)) {
            gestionada = r;
        } else {
            gestionada = em.find(Reserva.class, r.getId());
        }

        if (gestionada == null) {
            return false;
        }

        em.remove(gestionada);
        return true;
    }

    /**
     * @see IReservasDAO#actualizaReserva(Reserva)
     */
    @Override
    public Reserva actualizaReserva(Reserva r) {
        if (r == null) {
            return null;
        }
        return em.merge(r);
    }
}