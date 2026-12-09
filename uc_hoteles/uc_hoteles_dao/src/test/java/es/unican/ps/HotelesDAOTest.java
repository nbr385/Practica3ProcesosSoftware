package es.unican.ps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.lang.reflect.Field;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import es.unican.ps.uc_hoteles.dominio.Categoria;
import es.unican.ps.uc_hoteles.dominio.Hotel;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

class HotelesDAOTest {

    @Mock
    private EntityManager em;

    private HotelesDAO hotelesDAO;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        hotelesDAO = new HotelesDAO();
        Field field = HotelesDAO.class.getDeclaredField("em");
        field.setAccessible(true);
        field.set(hotelesDAO, em);
    }

    @Test
    void crearHotelValidoPersiste() {
        Hotel hotel = new Hotel("Hotel Sardinero", "Plaza de Italia 1", "Santander", Categoria.FOUR_STARS);
        Hotel resultado = hotelesDAO.crearHotel(hotel);
        assertNotNull(resultado);
        assertEquals(hotel, resultado);
        verify(em).persist(hotel);
    }

    @Test
    void crearHotelNulo() {
        Hotel resultado = hotelesDAO.crearHotel(null);
        assertNull(resultado);
        verifyNoInteractions(em);
        verify(em, never()).persist(any());
    }

    @Test
    void crearHotelCuandoYaExiste() {
        Hotel hotel = new Hotel("Hotel Sardinero", "Plaza de Italia 1", "Santander", Categoria.FOUR_STARS);
        doThrow(new EntityExistsException("El hotel ya existe")).when(em).persist(hotel);
        assertThrows(EntityExistsException.class, () -> hotelesDAO.crearHotel(hotel));
        verify(em).persist(hotel);
    }

    @Test
    void crearHotelCuandoEntityManagerFalla() {
        Hotel hotel = new Hotel("Hotel Sardinero", "Plaza de Italia 1", "Santander", Categoria.FOUR_STARS);
        doThrow(new PersistenceException("Error de persistencia")).when(em).persist(hotel);
        assertThrows(PersistenceException.class, () -> hotelesDAO.crearHotel(hotel));
        verify(em).persist(hotel);
    }
}