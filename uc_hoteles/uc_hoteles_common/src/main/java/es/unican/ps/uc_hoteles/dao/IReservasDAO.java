package es.unican.ps.uc_hoteles.dao;

import es.unican.ps.uc_hoteles.dominio.Reserva;
import jakarta.ejb.Local;

import java.util.List;

@Local
public interface IReservasDAO {

    /**
     * Busca una reserva a partir de su identificador único.
     *
     * @param id identificador de la reserva.
     * @return la reserva encontrada, o null si no existe ninguna con ese identificador.
     */
    public Reserva reserva(int id);

    /**
     * Obtiene la lista completa de reservas registradas en la base de datos.
     *
     * @return lista con todas las reservas existentes.
     */
    public List<Reserva> reservas();

    /**
     * Persiste una nueva reserva en la base de datos.
     *
     * @param r reserva que se desea crear.
     * @return la reserva persistida, o null si no se pudo crear.
     */
    public Reserva creaReserva(Reserva r);

    /**
     * Elimina una reserva existente de la base de datos.
     *
     * @param r reserva que se desea eliminar.
     * @return true si la reserva se eliminó correctamente, false en caso contrario.
     */
    public boolean eliminaReserva(Reserva r);

    /**
     * Actualiza los datos de una reserva existente en la base de datos.
     *
     * @param r reserva con los datos modificados.
     * @return la reserva actualizada.
     */
    public Reserva actualizaReserva(Reserva r);
}