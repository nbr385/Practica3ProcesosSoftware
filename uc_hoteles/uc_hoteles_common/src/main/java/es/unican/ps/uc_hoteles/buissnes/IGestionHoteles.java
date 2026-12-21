package es.unican.ps.uc_hoteles.buissnes;

import es.unican.ps.uc_hoteles.dominio.Hotel;
import es.unican.ps.uc_hoteles.dominio.TipoHabitacion;
import jakarta.ejb.Local;
import es.unican.ps.uc_hoteles.dominio.Habitacion;

@Local 
public interface IGestionHoteles {

    /**
     * Añade una nueva habitación a un hotel determinado.
     *
     * @param habitacion habitación que se desea añadir.
     * @param hotel hotel al que se asociará la habitación.
     * @return true si la habitación se añadió correctamente, false en caso contrario.
     */
    public boolean anhadirHabitacion(Habitacion habitacion, Hotel hotel);

    /**
     * Modifica los datos de una habitación existente en un hotel determinado.
     *
     * @param habitacion habitación con los datos actualizados.
     * @param hotel hotel al que pertenece la habitación.
     * @return la habitacion modificada, o null si no se pudo realizar la modificación.
     */
    public Habitacion modificarHabitacion(Habitacion habitacion, Hotel hotel);

    /**
     * Elimina una habitación de un tipo concreto perteneciente a un hotel.
     *
     * @param tipo tipo de habitación que se desea eliminar.
     * @param hotel hotel del que se eliminará la habitación.
     * @return true si la habitación se eliminó correctamente, false en caso contrario.
     */
    public boolean eliminarHabitacion(TipoHabitacion tipo, Hotel hotel);

    /**
     * Consulta la información de un hotel a partir de su nombre.
     *
     * @param nombre nombre del hotel a buscar.
     * @return el Hotel encontrado, o null si no existe ninguno con ese nombre.
     */
    public Hotel consultarHotel(String nombre);
}