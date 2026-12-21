package es.unican.ps.uc_hoteles.dao;

import es.unican.ps.uc_hoteles.dominio.Hotel;
import jakarta.ejb.Local;

import java.util.List;

@Local
public interface IHotelesDAO {

    /**
     * Obtiene la lista completa de hoteles registrados en la base de datos.
     *
     * @return lista con todos los hoteles existentes.
     */
    public List<Hotel> hoteles();

    /**
     * Persiste un nuevo hotel en la base de datos.
     *
     * @param h hotel que se desea crear.
     * @return el hotel persistido, o null si no se pudo crear.
     */
    public Hotel crearHotel(Hotel h);

    /**
     * Elimina un hotel existente de la base de datos.
     *
     * @param h hotel que se desea eliminar.
     * @return true si el hotel se eliminó correctamente, false en caso contrario.
     */
    public boolean eliminaHotel(Hotel h);

    /**
     * Actualiza los datos de un hotel existente en la base de datos.
     *
     * @param h hotel con los datos modificados.
     * @return el hotel actualizado.
     */
    public Hotel actualizaHotel(Hotel h);

    /**
     * Busca un hotel a partir de su identificador único.
     *
     * @param id identificador del hotel.
     * @return el hotel encontrado, o null si no existe ninguno con ese identificador.
     */
    public Hotel hotelporId(long id);

    /**
     * Obtiene todos los hoteles situados en una localidad concreta.
     *
     * @param localidad nombre de la localidad.
     * @return lista de hoteles ubicados en dicha localidad.
     */
    public List<Hotel> hotelesPorLocalidad(String localidad);

    /**
     * Busca un hotel a partir de su nombre.
     *
     * @param nombre nombre del hotel.
     * @return el hotel encontrado, o null si no existe ninguno con ese nombre.
     */
    public Hotel hotel(String nombre);
}