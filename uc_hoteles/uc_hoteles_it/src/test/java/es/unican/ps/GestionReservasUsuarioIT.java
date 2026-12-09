package es.unican.ps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.unican.ps.uc_hoteles.buissnes.IGestionReservasUsuario;
import es.unican.ps.uc_hoteles.dao.IHotelesDAO;
import es.unican.ps.uc_hoteles.dao.IReservasDAO;
import es.unican.ps.uc_hoteles.dominio.Categoria;
import es.unican.ps.uc_hoteles.dominio.Habitacion;
import es.unican.ps.uc_hoteles.dominio.Hotel;
import es.unican.ps.uc_hoteles.dominio.Reserva;
import es.unican.ps.uc_hoteles.dominio.ReservaTipoHabitacion;
import es.unican.ps.uc_hoteles.dominio.TipoHabitacion;
import jakarta.ejb.embeddable.EJBContainer;

public class GestionReservasUsuarioIT {

    private static EJBContainer ec;
    private static IGestionReservasUsuario sut;
    private static IHotelesDAO hotelesDao;
    private static IReservasDAO reservasDao;

    private Hotel hotel;
    private Hotel otroHotel;

    @BeforeAll
    static void initContainer() throws Exception {
        String glassfishHome = System.getenv("GLASSFISH_HOME");
        if (glassfishHome == null || glassfishHome.isBlank()) {
            throw new IllegalStateException("La variable de entorno GLASSFISH_HOME no está definida.");
        }

        File domainDir = new File(glassfishHome, "domains/domain1");
        File domainXml = new File(domainDir, "config/domain.xml");

        Map<String, Object> properties = new HashMap<>();
        properties.put("org.glassfish.ejb.embedded.glassfish.installation.root", glassfishHome);
        properties.put("org.glassfish.ejb.embedded.glassfish.instance.root", domainDir.getAbsolutePath());
        properties.put("org.glassfish.ejb.embedded.glassfish.configuration.file", domainXml.getAbsolutePath());

        ec = EJBContainer.createEJBContainer(properties);

        sut = (IGestionReservasUsuario) ec.getContext()
                .lookup("java:global/ejb-app/uc_hoteles_buissnes-1_0-SNAPSHOT/GestionReservasUsuario!es.unican.ps.uc_hoteles.buissnes.IGestionReservasUsuario");
        hotelesDao = (IHotelesDAO) ec.getContext()
                .lookup("java:global/ejb-app/uc_hoteles_dao-1_0-SNAPSHOT/HotelesDAO!es.unican.ps.uc_hoteles.dao.IHotelesDAO");
        reservasDao = (IReservasDAO) ec.getContext()
                .lookup("java:global/ejb-app/uc_hoteles_dao-1_0-SNAPSHOT/ReservasDAO!es.unican.ps.uc_hoteles.dao.IReservasDAO");
    }

    @AfterAll
    static void closeContainer() {
        if (ec != null) {
            ec.close();
        }
    }

    @BeforeEach
    void setUp() {
        limpiarDatosPrueba();

        // 1. Persistir primero el hotel sin habitaciones (evita error por falta de cascade = PERSIST)
        Hotel hSardinero = new Hotel();
        hSardinero.setNombre("Hotel IT Sardinero");
        hSardinero.setDireccion("Av. Reina Victoria 10");
        hSardinero.setLocalidad("Santander");
        hSardinero.setEstrellas(Categoria.FOUR_STARS);
        hSardinero = hotelesDao.crearHotel(hSardinero);

        // 2. Añadir habitaciones y actualizar mediante merge
        Habitacion doble = new Habitacion();
        doble.setTipo(TipoHabitacion.DOBLE);
        doble.setPrecioPorNoche(85.0f);
        doble.setDisponibles(2);

        Habitacion suite = new Habitacion();
        suite.setTipo(TipoHabitacion.SUITE);
        suite.setPrecioPorNoche(160.0f);
        suite.setDisponibles(1);

        hSardinero.getHabitaciones().add(doble);
        hSardinero.getHabitaciones().add(suite);
        hotel = hotelesDao.actualizaHotel(hSardinero);
    }

    @AfterEach
    void tearDown() {
        limpiarDatosPrueba();
        hotel = null;
        otroHotel = null;
    }

    private void limpiarDatosPrueba() {
        // 1. Borrar primero las reservas de los hoteles de prueba (por claves foráneas)
        List<Reserva> todasReservas = reservasDao.reservas();
        if (todasReservas != null) {
            for (Reserva r : todasReservas) {
                if (r.getHotelReservado() != null
                        && ("Hotel IT Sardinero".equals(r.getHotelReservado().getNombre())
                        || "Otro Hotel IT".equals(r.getHotelReservado().getNombre()))) {
                    reservasDao.eliminaReserva(r);
                }
            }
        }

        // 2. Borrar los hoteles de prueba recorriendo la lista (porque el @Id de Hotel es long, no String)
        List<Hotel> todosHoteles = hotelesDao.hoteles();
        if (todosHoteles != null) {
            for (Hotel h : todosHoteles) {
                if ("Hotel IT Sardinero".equals(h.getNombre()) || "Otro Hotel IT".equals(h.getNombre())) {
                    hotelesDao.eliminaHotel(h);
                }
            }
        }
    }

    @Test
    void testConsultarDisponibilidadSinReservas() {
        Date entrada = aDate(2026, 7, 10);
        Date salida = aDate(2026, 7, 15);

        List<Habitacion> disponibles = sut.consultarDisponibilidad("Hotel IT Sardinero", entrada, salida);

        assertNotNull(disponibles);
        assertEquals(2, disponibles.size());
        assertEquals(2, buscarHabitacionPorTipo(disponibles, TipoHabitacion.DOBLE).getDisponibles());
        assertEquals(1, buscarHabitacionPorTipo(disponibles, TipoHabitacion.SUITE).getDisponibles());
    }

    @Test
    void testConsultarDisponibilidadReservaSolapadaDescuentaYAgotaTipo() {
        Date entrada = aDate(2026, 7, 10);
        Date salida = aDate(2026, 7, 15);

        Habitacion habDobleBd = buscarHabitacionPorTipo(hotel.getHabitaciones(), TipoHabitacion.DOBLE);
        Habitacion habSuiteBd = buscarHabitacionPorTipo(hotel.getHabitaciones(), TipoHabitacion.SUITE);

        Reserva reservaSolapada = new Reserva();
        reservaSolapada.setHotelReservado(hotel);
        reservaSolapada.setFechaEntrada(aDate(2026, 7, 12));
        reservaSolapada.setFechaSalida(aDate(2026, 7, 14));
        reservaSolapada.getReservasPorTipo().add(crearLinea(habDobleBd, 1));
        reservaSolapada.getReservasPorTipo().add(crearLinea(habSuiteBd, 1));
        reservasDao.creaReserva(reservaSolapada);

        List<Habitacion> disponibles = sut.consultarDisponibilidad("Hotel IT Sardinero", entrada, salida);

        assertNotNull(disponibles);
        assertEquals(1, disponibles.size());
        assertEquals(TipoHabitacion.DOBLE, disponibles.get(0).getTipo());
        assertEquals(1, disponibles.get(0).getDisponibles());
    }

    @Test
    void testConsultarDisponibilidadReservaFueraDeRangoNoSolapa() {
        Date entrada = aDate(2026, 7, 10);
        Date salida = aDate(2026, 7, 15);

        Habitacion habSuiteBd = buscarHabitacionPorTipo(hotel.getHabitaciones(), TipoHabitacion.SUITE);

        Reserva reservaAnterior = new Reserva();
        reservaAnterior.setHotelReservado(hotel);
        reservaAnterior.setFechaEntrada(aDate(2026, 7, 1));
        reservaAnterior.setFechaSalida(aDate(2026, 7, 10));
        reservaAnterior.getReservasPorTipo().add(crearLinea(habSuiteBd, 1));
        reservasDao.creaReserva(reservaAnterior);

        List<Habitacion> disponibles = sut.consultarDisponibilidad("Hotel IT Sardinero", entrada, salida);

        assertNotNull(disponibles);
        assertEquals(2, disponibles.size());
        assertEquals(2, buscarHabitacionPorTipo(disponibles, TipoHabitacion.DOBLE).getDisponibles());
        assertEquals(1, buscarHabitacionPorTipo(disponibles, TipoHabitacion.SUITE).getDisponibles());
    }

    @Test
    void testConsultarDisponibilidadReservaDeOtroHotelNoAfecta() {
        Date entrada = aDate(2026, 7, 10);
        Date salida = aDate(2026, 7, 15);

        Hotel hOtro = new Hotel();
        hOtro.setNombre("Otro Hotel IT");
        hOtro.setDireccion("Calle Alta 20");
        hOtro.setLocalidad("Santander");
        hOtro.setEstrellas(Categoria.FIVE_STARS);
        hOtro = hotelesDao.crearHotel(hOtro);

        Habitacion suiteOtro = new Habitacion();
        suiteOtro.setTipo(TipoHabitacion.SUITE);
        suiteOtro.setPrecioPorNoche(200.0f);
        suiteOtro.setDisponibles(1);

        hOtro.getHabitaciones().add(suiteOtro);
        otroHotel = hotelesDao.actualizaHotel(hOtro);

        Habitacion habSuiteOtroBd = buscarHabitacionPorTipo(otroHotel.getHabitaciones(), TipoHabitacion.SUITE);

        Reserva reservaOtroHotel = new Reserva();
        reservaOtroHotel.setHotelReservado(otroHotel);
        reservaOtroHotel.setFechaEntrada(aDate(2026, 7, 11));
        reservaOtroHotel.setFechaSalida(aDate(2026, 7, 13));
        reservaOtroHotel.getReservasPorTipo().add(crearLinea(habSuiteOtroBd, 1));
        reservasDao.creaReserva(reservaOtroHotel);

        List<Habitacion> disponibles = sut.consultarDisponibilidad("Hotel IT Sardinero", entrada, salida);

        assertNotNull(disponibles);
        assertEquals(2, disponibles.size());
        assertEquals(1, buscarHabitacionPorTipo(disponibles, TipoHabitacion.SUITE).getDisponibles());
    }

    @Test
    void testConsultarDisponibilidadFechasInvertidasONulasDevuelveNull() {
        Date entrada = aDate(2026, 7, 15);
        Date salida = aDate(2026, 7, 10);

        assertNull(sut.consultarDisponibilidad("Hotel IT Sardinero", entrada, salida));
        assertNull(sut.consultarDisponibilidad("Hotel IT Sardinero", null, salida));
        assertNull(sut.consultarDisponibilidad("Hotel IT Sardinero", entrada, null));
    }

    @Test
    void testConsultarDisponibilidadHotelNoEncontradoDevuelveListaVacia() {
        Date entrada = aDate(2026, 7, 10);
        Date salida = aDate(2026, 7, 15);

        List<Habitacion> disponibles = sut.consultarDisponibilidad("Hotel IT Inexistente", entrada, salida);

        assertNotNull(disponibles);
        assertTrue(disponibles.isEmpty());
    }

    private Habitacion buscarHabitacionPorTipo(List<Habitacion> habitaciones, TipoHabitacion tipo) {
        for (Habitacion hab : habitaciones) {
            if (hab.getTipo() == tipo) {
                return hab;
            }
        }
        return null;
    }

    private ReservaTipoHabitacion crearLinea(Habitacion hab, int cantidad) {
        ReservaTipoHabitacion rth = new ReservaTipoHabitacion();
        rth.setTipoHabitacion(hab);
        rth.setNumHabitaciones(cantidad);
        return rth;
    }

    private Date aDate(int anio, int mes, int dia) {
        return Date.from(LocalDate.of(anio, mes, dia)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant());
    }
}