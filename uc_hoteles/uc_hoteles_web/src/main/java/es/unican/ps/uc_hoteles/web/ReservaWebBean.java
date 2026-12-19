package es.unican.ps.uc_hoteles.web;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import es.unican.ps.uc_hoteles.buissnes.IGestionReservasUsuario;
import es.unican.ps.uc_hoteles.dominio.DatosCliente;
import es.unican.ps.uc_hoteles.dominio.DatosPago;
import es.unican.ps.uc_hoteles.dominio.Habitacion;
import es.unican.ps.uc_hoteles.dominio.Hotel;
import es.unican.ps.uc_hoteles.dominio.Reserva;
import es.unican.ps.uc_hoteles.dominio.TipoTarjeta;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named
@SessionScoped
public class ReservaWebBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private IGestionReservasUsuario gestionReservas;

    // Paso 1: Búsqueda de hotel (por nombre y/o localidad)
    private String localidadBusqueda;
    private List<Hotel> hotelesEncontrados = new ArrayList<>();
    private String nombreHotel;

    // Paso 2: Selección de fechas y hotel en listaHoteles.xhtml
    private Date fechaEntrada;
    private Date fechaSalida;

    // Paso 3: Disponibilidad y selección de habitaciones
    private List<LineaSeleccionHabitacion> lineasDisponibilidad = new ArrayList<>();
    private Reserva reservaActual;

    // Paso 4: Datos del cliente y pago
    private DatosCliente cliente = new DatosCliente();
    private DatosPago datosPago = new DatosPago();


    /**
     * Busca hoteles por localidad y/o nombre y navega a listaHoteles.xhtml.
     */
    public String buscarHoteles() {
        boolean tieneLocalidad = localidadBusqueda != null && !localidadBusqueda.isBlank();
        boolean tieneNombre = nombreHotel != null && !nombreHotel.isBlank();

        hotelesEncontrados = new ArrayList<>();

        if (tieneLocalidad) {
            // Si hay localidad (sola o con nombre), se busca por localidad
            List<Hotel> porLocalidad = gestionReservas.buscarHotelPorLocalidad(localidadBusqueda.trim());
            if (porLocalidad != null) {
                hotelesEncontrados.addAll(porLocalidad);
            }
        } else if (tieneNombre) {
            // Si solo hay nombre, se busca por nombre
            Hotel h = gestionReservas.buscarHotelPorNombre(nombreHotel.trim());
            if (h != null) {
                hotelesEncontrados.add(h);
            }
        } else {
            addMensaje("Debes indicar un nombre de hotel o una localidad.");
            return null;
        }

        if (hotelesEncontrados.isEmpty()) {
            addMensaje("No se han encontrado hoteles para los criterios indicados.");
            return null;
        }

        return "listaHoteles";
    }

    /**
     * Se invoca desde el botón "ver Disponibilidad" de cada fila en listaHoteles.xhtml.
     */
    public String verDisponibilidad(Hotel hotel) {
        if (hotel == null) {
            addMensaje("Debes seleccionar un hotel válido.");
            return null;
        }
        this.nombreHotel = hotel.getNombre();
        return consultarDisponibilidad();
    }

    /**
     * Consulta la disponibilidad e inicia la reserva.
     */
    public String consultarDisponibilidad() {
        if (nombreHotel == null || nombreHotel.isBlank() || fechaEntrada == null || fechaSalida == null) {
            addMensaje("Debes indicar el hotel y las fechas de entrada y salida.");
            return null;
        }

        Date hoy = obtenerHoySinHora();
        if (fechaEntrada.before(hoy)) {
            addMensaje("La fecha de entrada debe ser hoy o una fecha futura.");
            return null;
        }
        if (!fechaSalida.after(fechaEntrada)) {
            addMensaje("La fecha de salida debe ser posterior a la fecha de entrada.");
            return null;
        }

        List<Habitacion> disponibles = gestionReservas.consultarDisponibilidad(nombreHotel, fechaEntrada, fechaSalida);
        if (disponibles == null || disponibles.isEmpty()) {
            addMensaje("No hay disponibilidad, pruebe otras fechas");
            return null;
        }

        reservaActual = gestionReservas.iniciarReserva(nombreHotel, fechaEntrada, fechaSalida);
        if (reservaActual == null) {
            addMensaje("No se ha encontrado el hotel indicado.");
            return null;
        }

        lineasDisponibilidad = new ArrayList<>();
        for (Habitacion h : disponibles) {
            lineasDisponibilidad.add(new LineaSeleccionHabitacion(h, 0));
        }

        return "seleccionarHabitaciones";
    }

    /**
     * Delega en negocio la validación y adición de las habitaciones seleccionadas.
     */
    public String seleccionarHabitaciones() {
        if (reservaActual == null) {
            return "buscarHotel";        
        }

        List<Habitacion> seleccionadas = new ArrayList<>();
        for (LineaSeleccionHabitacion linea : lineasDisponibilidad) {
            if (linea.getCantidadSeleccionada() < 0) {
                addMensaje("La cantidad no puede ser negativa.");
                return null;
            }
            if (linea.getCantidadSeleccionada() > 0) {
                Habitacion h = new Habitacion();
                h.setTipo(linea.getHabitacion().getTipo());
                h.setPrecioPorNoche(linea.getHabitacion().getPrecioPorNoche());
                h.setDisponibles(linea.getCantidadSeleccionada());
                seleccionadas.add(h);
            }
        }

        Reserva actualizada = gestionReservas.anhadirHabitaciones(reservaActual, seleccionadas);
        if (actualizada == null) {
            addMensaje("Selección no válida o sin disponibilidad suficiente.");
            return null;
        }

        reservaActual = actualizada;
        cliente = new DatosCliente();
        datosPago = new DatosPago();
        return "datosCliente";
    }

    /**
     * Delega en negocio el registro de datos del cliente/pago y confirma la reserva.
     */
    public String confirmarReserva() {
        if (reservaActual == null) {
            return "buscarHotel";
        }

        Reserva actualizada = gestionReservas.registrarDatosCliente(reservaActual, cliente, datosPago);
        if (actualizada == null) {
            addMensaje("Error al registrar los datos del cliente y de pago.");
            return null;
        }
        reservaActual = actualizada;

        Reserva guardada = gestionReservas.realizaReserva(reservaActual);
        if (guardada != null) {
            reservaActual = guardada;
        } else {
            gestionReservas.confirmarReserva(reservaActual);
        }

        return "confirmacionReserva";
    }

    /**
     * Reinicia el estado para realizar una nueva reserva.
     */
    public String nuevaReserva() {
        localidadBusqueda = null;
        hotelesEncontrados = new ArrayList<>();
        nombreHotel = null;
        fechaEntrada = null;
        fechaSalida = null;
        lineasDisponibilidad = new ArrayList<>();
        reservaActual = null;
        cliente = new DatosCliente();
        datosPago = new DatosPago();
        return "buscarHotel";
    }

    private Date obtenerHoySinHora() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private void addMensaje(String texto) {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx != null) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, texto));
        }
    }

    public TipoTarjeta[] getTiposTarjeta() {
        return TipoTarjeta.values();
    }

    // Clase auxiliar para vincular cada fila de <h:dataTable> con la cantidad deseada
    public static class LineaSeleccionHabitacion implements Serializable {
        private static final long serialVersionUID = 1L;
        private Habitacion habitacion;
        private int cantidadSeleccionada;

        public LineaSeleccionHabitacion() {
        }

        public LineaSeleccionHabitacion(Habitacion habitacion, int cantidadSeleccionada) {
            this.habitacion = habitacion;
            this.cantidadSeleccionada = cantidadSeleccionada;
        }

        public Habitacion getHabitacion() {
            return habitacion;
        }

        public void setHabitacion(Habitacion habitacion) {
            this.habitacion = habitacion;
        }

        public int getCantidadSeleccionada() {
            return cantidadSeleccionada;
        }

        public void setCantidadSeleccionada(int cantidadSeleccionada) {
            this.cantidadSeleccionada = cantidadSeleccionada;
        }
    }

    // Getters y Setters
    public String getLocalidadBusqueda() {
        return localidadBusqueda;
    }

    public void setLocalidadBusqueda(String localidadBusqueda) {
        this.localidadBusqueda = localidadBusqueda;
    }

    public List<Hotel> getHotelesEncontrados() {
        return hotelesEncontrados;
    }

    public void setHotelesEncontrados(List<Hotel> hotelesEncontrados) {
        this.hotelesEncontrados = hotelesEncontrados;
    }

    public String getNombreHotel() {
        return nombreHotel;
    }

    public void setNombreHotel(String nombreHotel) {
        this.nombreHotel = nombreHotel;
    }

    public Date getFechaEntrada() {
        return fechaEntrada;
    }

    public void setFechaEntrada(Date fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public Date getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(Date fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public List<LineaSeleccionHabitacion> getLineasDisponibilidad() {
        return lineasDisponibilidad;
    }

    public void setLineasDisponibilidad(List<LineaSeleccionHabitacion> lineasDisponibilidad) {
        this.lineasDisponibilidad = lineasDisponibilidad;
    }

    public Reserva getReservaActual() {
        return reservaActual;
    }

    public void setReservaActual(Reserva reservaActual) {
        this.reservaActual = reservaActual;
    }

    public DatosCliente getCliente() {
        return cliente;
    }

    public void setCliente(DatosCliente cliente) {
        this.cliente = cliente;
    }

    public DatosPago getDatosPago() {
        return datosPago;
    }

    public void setDatosPago(DatosPago datosPago) {
        this.datosPago = datosPago;
    }
}