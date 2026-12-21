package es.unican.ps.uc_hoteles.buissnes;

import es.unican.ps.uc_hoteles.dominio.Reserva;
import jakarta.ejb.Local;
import es.unican.ps.uc_hoteles.dominio.Hotel;
import java.util.List;

@Local
public interface IGestionReservasGerente {

    /**
     * Consulta todas las reservas asociadas a un hotel determinado.
     *
     * @param hotel hotel cuyas reservas se desean consultar.
     * @return lista de reservas del hotel indicado.
     */
    public List<Reserva> consultarReservas(Hotel hotel);
}