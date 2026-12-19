package es.unican.ps;

import es.unican.ps.uc_hoteles.dominio.Categoria;
import es.unican.ps.uc_hoteles.dominio.Habitacion;
import es.unican.ps.uc_hoteles.dominio.Hotel;
import es.unican.ps.uc_hoteles.dominio.TipoHabitacion;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Singleton
@Startup
public class InicializadorDatos {

    @PersistenceContext(unitName = "UCHoteles")
    private EntityManager em;

    @PostConstruct
    public void inicializarDatos() {
        Hotel hotel1 = new Hotel("Hotel Sardinero", "Plaza de Italia 1", "Santander", Categoria.FOUR_STARS);
        Habitacion h1 = new Habitacion(80.0, 5, TipoHabitacion.INDIVIDUAL);
        Habitacion h2 = new Habitacion(120.0, 10, TipoHabitacion.DOBLE);
        Habitacion h3 = new Habitacion(200.0, 2, TipoHabitacion.SUITE);

        em.persist(h1);
        em.persist(h2);
        em.persist(h3);
        hotel1.addHabitacion(h1);
        hotel1.addHabitacion(h2);
        hotel1.addHabitacion(h3);
        em.persist(hotel1);

        Hotel hotel2 = new Hotel("Hotel Bahia", "Calle Cádiz 22", "Santander", Categoria.FOUR_STARS);
        Habitacion h4 = new Habitacion(95.0, 4, TipoHabitacion.DOBLE);
        em.persist(h4);
        hotel2.addHabitacion(h4);
        em.persist(hotel2);
    }

    @PreDestroy
    public void limpiarDatos() {
        em.createQuery("DELETE FROM ReservaTipoHabitacion").executeUpdate();
        em.createQuery("DELETE FROM Reserva").executeUpdate();
        em.createQuery("DELETE FROM Habitacion").executeUpdate();
        em.createQuery("DELETE FROM Hotel").executeUpdate();
        em.createQuery("DELETE FROM DatosCliente").executeUpdate();
    }
}