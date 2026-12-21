package es.unican.ps.uc_hoteles.buissnes;

import es.unican.ps.uc_hoteles.dominio.Reserva;
import jakarta.ejb.Local;
import es.unican.ps.uc_hoteles.dominio.Hotel;
import es.unican.ps.uc_hoteles.dominio.DatosCliente;
import es.unican.ps.uc_hoteles.dominio.DatosPago;
import es.unican.ps.uc_hoteles.dominio.Habitacion;
import java.util.Date;
import java.util.List;

@Local
public interface IGestionReservasUsuario {

    /**
     * Persiste y confirma una reserva en el sistema.
     *
     * @param r reserva a realizar.
     * @return la reserva guardada y confirmada, o null si no se pudo realizar.
     */
    public Reserva realizaReserva(Reserva r);

    /**
     * Cancela una reserva existente a partir de su identificador.
     *
     * @param id identificador único de la reserva a cancelar.
     * @return true si la reserva se canceló correctamente, false en caso contrario.
     */
    public boolean cancelarReserva(int id);

    /**
     * Consulta los datos de una reserva a partir de su identificador y del DNI del cliente.
     *
     * @param id identificador único de la reserva.
     * @param dni DNI del cliente asociado a la reserva.
     * @return la reserva encontrada, o null si no existe o no coincide con el DNI.
     */
    public Reserva consultarReserva(int id, String dni);

    /**
     * Busca un hotel por su nombre.
     *
     * @param nombre nombre del hotel a buscar.
     * @return el hotel encontrado, o null si no existe ninguno con ese nombre.
     */
    public Hotel buscarHotelPorNombre(String nombre);

    /**
     * Busca todos los hoteles ubicados en una localidad determinada.
     *
     * @param localidad nombre de la localidad.
     * @return lista de hoteles encontrados en dicha localidad.
     */
    public List<Hotel> buscarHotelPorLocalidad(String localidad);

    /**
     * Consulta las habitaciones disponibles de un hotel para un rango de fechas concreto.
     *
     * @param nombreHotel nombre del hotel.
     * @param fechaEntrada fecha de entrada deseada.
     * @param fechaSalida fecha de salida deseada.
     * @return lista de habitaciones con la disponibilidad para esas fechas.
     */
    public List<Habitacion> consultarDisponibilidad(String nombreHotel, Date fechaEntrada, Date fechaSalida);

    /**
     * Inicia una nueva reserva en memoria con el hotel y las fechas seleccionadas.
     *
     * @param nombreHotel nombre del hotel a reservar.
     * @param fechaEntrada fecha de entrada.
     * @param fechaSalida fecha de salida.
     * @return la nueva reserva inicializada.
     */
    public Reserva iniciarReserva(String nombreHotel, Date fechaEntrada, Date fechaSalida);

    /**
     * Añade las habitaciones seleccionadas por el usuario a una reserva en curso.
     *
     * @param r reserva en curso.
     * @param habitacionesSeleccionadas lista de habitaciones elegidas.
     * @return la reserva actualizada con las habitaciones seleccionadas.
     */
    public Reserva anhadirHabitaciones(Reserva r, List<Habitacion> habitacionesSeleccionadas);

    /**
     * Asocia los datos del cliente y de pago a una reserva en curso.
     *
     * @param r reserva en curso.
     * @param cliente datos personales del cliente.
     * @param datosPago datos de la tarjeta/pago.
     * @return la reserva actualizada con los datos del cliente y de pago.
     */
    public Reserva registrarDatosCliente(Reserva r, DatosCliente cliente, DatosPago datosPago);
}