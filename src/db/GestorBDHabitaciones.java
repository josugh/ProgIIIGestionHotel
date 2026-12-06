package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import domain.EstadoHabitacion;
import domain.EstadoReserva;
import domain.Habitacion;
import domain.Hotel;
import domain.IncidenciasHabitacion;
import domain.Reserva;
import domain.TipoHabitacion;

public class GestorBDHabitaciones {

	private static final Logger LOGGER = Logger.getLogger(GestorBDHabitaciones.class.getName());

	private static Hotel hotelCargado;

	private boolean disponible;

	public GestorBDHabitaciones() {
		disponible = crearTablas();
	}

	public boolean isDisponible() {
		return disponible;
	}

	private boolean crearTablas() {
		String sqlHabitacion = "CREATE TABLE IF NOT EXISTS habitacion ("
				+ "numero INTEGER PRIMARY KEY, "
				+ "planta INTEGER NOT NULL, "
				+ "tipo TEXT NOT NULL, "
				+ "precio_noche REAL NOT NULL, "
				+ "estado TEXT NOT NULL)";
		String sqlIncidencia = "CREATE TABLE IF NOT EXISTS incidencia ("
				+ "id INTEGER PRIMARY KEY, "
				+ "numero_habitacion INTEGER NOT NULL, "
				+ "descripcion TEXT NOT NULL, "
				+ "fecha_apertura TEXT NOT NULL, "
				+ "resuelta INTEGER NOT NULL, "
				+ "FOREIGN KEY (numero_habitacion) REFERENCES habitacion(numero) ON DELETE CASCADE)";
		try (Connection con = ConexionDB.conectar(); Statement st = con.createStatement()) {
			st.executeUpdate(sqlHabitacion);
			st.executeUpdate(sqlIncidencia);
			return true;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "No se han podido crear las tablas", e);
			return false;
		}
	}

	public synchronized void cargarEn(Hotel hotel) {
		if (!disponible || hotelCargado == hotel) {
			return;
		}
		hotelCargado = hotel;
		List<Habitacion> habitaciones = hotel.getHabitaciones();
		List<IncidenciasHabitacion> incidencias = hotel.getIncidencias();
		List<Habitacion> guardadas = cargarHabitaciones();
		if (guardadas.isEmpty()) {
			for (Habitacion h : habitaciones) {
				insertarHabitacion(h);
			}
			for (IncidenciasHabitacion inc : incidencias) {
				insertarIncidencia(inc);
			}
			return;
		}
		for (Habitacion g : guardadas) {
			Habitacion h = hotel.buscarHabitacion(g.getNumero());
			if (h == null) {
				habitaciones.add(g);
			} else {
				h.setPlanta(g.getPlanta());
				h.setTipo(g.getTipo());
				h.setPrecioNoche(g.getPrecioNoche());
				h.cambiarEstado(g.getEstado());
			}
		}
		List<Habitacion> borradas = new ArrayList<>();
		for (Habitacion h : habitaciones) {
			if (buscar(guardadas, h.getNumero()) == null) {
				if (hotel.tieneReservasActivas(h)) {
					insertarHabitacion(h);
				} else {
					borradas.add(h);
				}
			}
		}
		habitaciones.removeAll(borradas);
		incidencias.clear();
		incidencias.addAll(cargarIncidencias(habitaciones));
		for (Habitacion h : habitaciones) {
			h.cambiarEstado(estadoCorrecto(h, hotel));
		}
		guardarEstados(habitaciones);
	}

	private EstadoHabitacion estadoCorrecto(Habitacion h, Hotel hotel) {
		for (IncidenciasHabitacion inc : hotel.getIncidencias()) {
			if (inc.getHabitacion() == h && !inc.isResuelta()) {
				return EstadoHabitacion.MANTENIMIENTO;
			}
		}
		boolean reservada = false;
		for (Reserva r : hotel.getReservas()) {
			if (r.getHabitacion() == h && r.getEstadoReserva() == EstadoReserva.EN_CURSO) {
				return EstadoHabitacion.OCUPADA;
			}
			if (r.getHabitacion() == h && r.getEstadoReserva().esModificable()) {
				reservada = true;
			}
		}
		if (reservada) {
			return EstadoHabitacion.RESERVADA;
		}
		return EstadoHabitacion.DISPONIBLE;
	}

	public Habitacion consultarHabitacion(int numero) {
		String sql = "SELECT numero, planta, tipo, precio_noche, estado FROM habitacion WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, numero);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new Habitacion(
							rs.getInt("numero"),
							rs.getInt("planta"),
							TipoHabitacion.valueOf(rs.getString("tipo")),
							rs.getDouble("precio_noche"),
							EstadoHabitacion.valueOf(rs.getString("estado")));
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al consultar la habitación " + numero, e);
		}
		return null;
	}

	public boolean guardarEstado(Habitacion h) {
		String sql = "UPDATE habitacion SET estado = ? WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, h.getEstado().name());
			ps.setInt(2, h.getNumero());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al guardar el estado de la habitación " + h.getNumero(), e);
			return false;
		}
	}

	public List<Habitacion> cargarHabitaciones() {
		List<Habitacion> lista = new ArrayList<>();
		String sql = "SELECT numero, planta, tipo, precio_noche, estado FROM habitacion ORDER BY numero";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(new Habitacion(
						rs.getInt("numero"),
						rs.getInt("planta"),
						TipoHabitacion.valueOf(rs.getString("tipo")),
						rs.getDouble("precio_noche"),
						EstadoHabitacion.valueOf(rs.getString("estado"))));
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al cargar las habitaciones", e);
		}
		return lista;
	}

	public List<IncidenciasHabitacion> cargarIncidencias(List<Habitacion> habitaciones) {
		List<IncidenciasHabitacion> lista = new ArrayList<>();
		String sql = "SELECT id, numero_habitacion, descripcion, fecha_apertura, resuelta FROM incidencia ORDER BY id";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Habitacion h = buscar(habitaciones, rs.getInt("numero_habitacion"));
				if (h != null) {
					lista.add(new IncidenciasHabitacion(
							rs.getInt("id"),
							h,
							rs.getString("descripcion"),
							LocalDate.parse(rs.getString("fecha_apertura")),
							rs.getInt("resuelta") == 1));
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al cargar las incidencias", e);
		}
		return lista;
	}

	private Habitacion buscar(List<Habitacion> habitaciones, int numero) {
		for (Habitacion h : habitaciones) {
			if (h.getNumero() == numero) {
				return h;
			}
		}
		return null;
	}

	public boolean insertarHabitacion(Habitacion h) {
		String sql = "INSERT INTO habitacion (numero, planta, tipo, precio_noche, estado) VALUES (?, ?, ?, ?, ?)";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, h.getNumero());
			ps.setInt(2, h.getPlanta());
			ps.setString(3, h.getTipo().name());
			ps.setDouble(4, h.getPrecioNoche());
			ps.setString(5, h.getEstado().name());
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al insertar la habitación " + h.getNumero(), e);
			return false;
		}
	}

	public boolean modificarHabitacion(Habitacion h) {
		String sql = "UPDATE habitacion SET planta = ?, tipo = ?, precio_noche = ?, estado = ? WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, h.getPlanta());
			ps.setString(2, h.getTipo().name());
			ps.setDouble(3, h.getPrecioNoche());
			ps.setString(4, h.getEstado().name());
			ps.setInt(5, h.getNumero());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al modificar la habitación " + h.getNumero(), e);
			return false;
		}
	}

	public void guardarEstados(List<Habitacion> habitaciones) {
		String sql = "UPDATE habitacion SET estado = ? WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			for (Habitacion h : habitaciones) {
				ps.setString(1, h.getEstado().name());
				ps.setInt(2, h.getNumero());
				ps.addBatch();
			}
			ps.executeBatch();
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al guardar los estados", e);
		}
	}

	public boolean borrarHabitacion(Habitacion h) {
		String sql = "DELETE FROM habitacion WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, h.getNumero());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al borrar la habitación " + h.getNumero(), e);
			return false;
		}
	}

	public int actualizarPrecioPorTipo(TipoHabitacion tipo, double precio) {
		String sql = "UPDATE habitacion SET precio_noche = ? WHERE tipo = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setDouble(1, precio);
			ps.setString(2, tipo.name());
			return ps.executeUpdate();
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al cambiar las tarifas", e);
			return 0;
		}
	}

	public boolean insertarIncidencia(IncidenciasHabitacion inc) {
		String sql = "INSERT INTO incidencia (id, numero_habitacion, descripcion, fecha_apertura, resuelta) VALUES (?, ?, ?, ?, ?)";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, inc.getIdIncidencia());
			ps.setInt(2, inc.getHabitacion().getNumero());
			ps.setString(3, inc.getDescripcion());
			ps.setString(4, inc.getFechaApertura().toString());
			ps.setInt(5, inc.isResuelta() ? 1 : 0);
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al insertar la incidencia " + inc.getIdIncidencia(), e);
			return false;
		}
	}

	public boolean resolverIncidencia(IncidenciasHabitacion inc) {
		String sql = "UPDATE incidencia SET resuelta = 1 WHERE id = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, inc.getIdIncidencia());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al resolver la incidencia " + inc.getIdIncidencia(), e);
			return false;
		}
	}
}