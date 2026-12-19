package es.unican.ps;

import java.util.List;

import es.unican.ps.uc_hoteles.dao.IHotelesDAO;
import es.unican.ps.uc_hoteles.dominio.Hotel;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class HotelesDAO implements IHotelesDAO {

    @PersistenceContext(unitName = "UCHoteles")
    private EntityManager em;

    @Override
    public Hotel hotel(String nombre) {
        if (nombre == null) {
            return null;
        }
        List<Hotel> res = em.createQuery("SELECT h FROM Hotel h WHERE h.nombre = :nombre", Hotel.class)
                .setParameter("nombre", nombre)
                .getResultList();
        return res.isEmpty() ? null : res.get(0);

    }

    @Override
    public Hotel hotelporId(long id) {
        return em.find(Hotel.class, id);
    }

    @Override
    public List<Hotel> hoteles() {
        return em.createQuery("SELECT h FROM Hotel h", Hotel.class).getResultList();
    }

    @Override
    public Hotel crearHotel(Hotel h) {
        if (h == null) {
            return null;
        }
        em.persist(h);
        return h;
    }

    @Override
    public boolean eliminaHotel(Hotel h) {
        if (h == null) {
            return false;
        }

        Hotel borrado = null;
        if (em.contains(h)) {
            borrado = h;
        } else if (h.getId() != 0) {
            borrado = em.find(Hotel.class, h.getId());
        } else if (h.getNombre() != null) {
            borrado = hotel(h.getNombre());
        }

        if (borrado == null) {
            return false;
        }

        em.remove(borrado);
        return true;
    }

    @Override
    public Hotel actualizaHotel(Hotel h) {
        if (h == null) {
            return null;
        }
        return em.merge(h);
    }

    @Override
    public List<Hotel> hotelesPorLocalidad(String localidad) {
        return em.createQuery(
                "SELECT h FROM Hotel h WHERE LOWER(h.localidad) = LOWER(:localidad)",
                Hotel.class)
                .setParameter("localidad", localidad)
                .getResultList();
    }
}