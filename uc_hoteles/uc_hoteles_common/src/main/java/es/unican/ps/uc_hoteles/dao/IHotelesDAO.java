package es.unican.ps.uc_hoteles.dao;

import es.unican.ps.uc_hoteles.dominio.Hotel;
import jakarta.ejb.Local;

import java.util.List;

@Local
public interface IHotelesDAO {
    public List<Hotel> hoteles();
    public Hotel crearHotel(Hotel h);
    public boolean eliminaHotel(Hotel h);
    public Hotel actualizaHotel(Hotel h);
    public Hotel hotelporId(long id);
    public List<Hotel> hotelesPorLocalidad(String localidad);
    public Hotel hotel(String nombre);
}